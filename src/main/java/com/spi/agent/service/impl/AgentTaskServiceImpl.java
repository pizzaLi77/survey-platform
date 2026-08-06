package com.spi.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.spi.agent.dto.AgentSubmitRequest;
import com.spi.agent.dto.AgentSubmitResponse;
import com.spi.agent.dto.AgentTaskMessage;
import com.spi.agent.entity.AgentTask;
import com.spi.agent.entity.AgentTaskStatus;
import com.spi.agent.mapper.AgentTaskMapper;
import com.spi.agent.mq.AgentTaskProducer;
import com.spi.agent.service.AgentTaskService;
import com.spi.agent.service.WebSocketNotifyService;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Agent 任务服务实现类。
 *
 * <p>负责任务提交、状态流转、任务取消和重复提交控制。</p>
 */
@Service
public class AgentTaskServiceImpl extends ServiceImpl<AgentTaskMapper, AgentTask> implements AgentTaskService {
    /**
     * MQ 消息创建时间格式。
     */
    private static final DateTimeFormatter MESSAGE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 任务创建后推送给前端的提示文案。
     */
    private static final String GENERATING_MESSAGE = "\u8c03\u67e5\u7ed3\u8bba\u6b63\u5728\u751f\u6210\u4e2d";

    /**
     * 用户取消任务后推送给前端的提示文案。
     */
    private static final String CANCELED_MESSAGE = "\u8c03\u67e5\u7ed3\u8bba\u751f\u6210\u5df2\u53d6\u6d88";

    /**
     * 同一调查内容提交生成任务时的分布式锁 key 前缀。
     */
    private static final String LOCK_KEY_PREFIX = "agent:conclusion:lock:";

    /**
     * Python Agent 查询任务取消状态时使用的 Redis key 前缀。
     */
    private static final String CANCEL_KEY_PREFIX = "agent:conclusion:cancel:";

    @Autowired
    private AgentTaskProducer producer;

    @Autowired
    private WebSocketNotifyService notifyService;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public AgentSubmitResponse submit(AgentSubmitRequest request) {
        if (request == null || !StringUtils.hasText(request.surveyContentId())) {
            throw new IllegalArgumentException("surveyContentId is required");
        }
        RLock lock = redissonClient.getLock(LOCK_KEY_PREFIX + request.surveyContentId());
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new IllegalStateException("surveyContentId is submitting agent task");
            }
            if (existsActiveTask(request.surveyContentId())) {
                throw new IllegalStateException("surveyContentId has active agent task");
            }

            return createAndSendTask(request);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("submit agent task interrupted", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 创建 Agent 任务并投递 RocketMQ 消息。
     *
     * @param request 前端提交的生成请求
     * @return Agent 任务 ID
     */
    private AgentSubmitResponse createAndSendTask(AgentSubmitRequest request) {
        LocalDateTime now = LocalDateTime.now();
        String taskId = "AGT" + System.currentTimeMillis();
        String traceId = "trace_" + UUID.randomUUID();
        String conclusionType = StringUtils.hasText(request.conclusionType())
                ? request.conclusionType()
                : "SMALL_CONCLUSION";

        AgentTask task = new AgentTask();
        task.setTaskId(taskId);
        task.setSurveyContentId(request.surveyContentId());
        task.setConclusionType(conclusionType);
        task.setBizType("CLAIM");
        task.setWebsocketKey(request.websocketKey());
        task.setStatus(AgentTaskStatus.INIT.getCode());
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        task.setTraceId(traceId);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        save(task);
        redissonClient.getBucket(CANCEL_KEY_PREFIX + taskId).delete();

        producer.send(new AgentTaskMessage(
                task.getTaskId(),
                task.getSurveyContentId(),
                task.getWebsocketKey(),
                task.getConclusionType(),
                task.getBizType(),
                "/internal/agent/tasks/" + task.getTaskId() + "/callback",
                task.getTraceId(),
                now.format(MESSAGE_TIME_FORMATTER)
        ));
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), GENERATING_MESSAGE);
        return new AgentSubmitResponse(task.getTaskId());
    }

    /**
     * 将任务标记为执行中。
     *
     * <p>只有 INIT 和 FAILED_RETRYABLE 状态允许切换到 RUNNING，避免已完成任务被重复消费覆盖。</p>
     *
     * @param taskId Agent 任务 ID
     */
    @Override
    public void markRunning(String taskId) {
        AgentTask task = getByTaskIdRequired(taskId);
        if (AgentTaskStatus.INIT.getCode().equals(task.getStatus())
                || AgentTaskStatus.FAILED_RETRYABLE.getCode().equals(task.getStatus())) {
            LocalDateTime now = LocalDateTime.now();
            task.setStatus(AgentTaskStatus.RUNNING.getCode());
            task.setStartTime(now);
            task.setUpdateTime(now);
            updateById(task);
        }
    }

    /**
     * 取消任务。
     *
     * <p>取消状态会同时写入数据库和 Redis。数据库用于最终一致性，
     * Redis 用于 Python Agent 在节点执行间快速感知取消。</p>
     *
     * @param taskId Agent 任务 ID
     */
    @Override
    public void cancel(String taskId) {
        AgentTask task = getByTaskIdRequired(taskId);
        LocalDateTime now = LocalDateTime.now();
        task.setStatus(AgentTaskStatus.CANCELED.getCode());
        task.setFinishTime(now);
        task.setUpdateTime(now);
        updateById(task);
        RBucket<Boolean> cancelBucket = redissonClient.getBucket(CANCEL_KEY_PREFIX + taskId);
        cancelBucket.set(Boolean.TRUE, 1, TimeUnit.DAYS);
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), CANCELED_MESSAGE);
    }

    /**
     * 判断任务是否已取消。
     *
     * <p>优先读取 Redis 取消标记，Redis 不存在时再回查数据库状态。</p>
     *
     * @param taskId Agent 任务 ID
     * @return true 表示任务已取消
     */
    @Override
    public boolean isCanceled(String taskId) {
        Boolean canceled = redissonClient.<Boolean>getBucket(CANCEL_KEY_PREFIX + taskId).get();
        if (Boolean.TRUE.equals(canceled)) {
            return true;
        }
        AgentTask task = getByTaskIdRequired(taskId);
        return AgentTaskStatus.CANCELED.getCode().equals(task.getStatus());
    }

    /**
     * 根据任务 ID 查询任务，不存在时抛出业务异常。
     *
     * @param taskId Agent 任务 ID
     * @return Agent 任务实体
     */
    @Override
    public AgentTask getByTaskIdRequired(String taskId) {
        AgentTask task = lambdaQuery().eq(AgentTask::getTaskId, taskId).one();
        if (task == null) {
            throw new IllegalArgumentException("Agent task not found: " + taskId);
        }
        return task;
    }

    /**
     * 判断同一调查内容是否存在未结束的 Agent 任务。
     *
     * @param surveyContentId 调查内容 ID
     * @return true 表示存在 INIT 或 RUNNING 状态的任务
     */
    private boolean existsActiveTask(String surveyContentId) {
        return count(new LambdaQueryWrapper<AgentTask>()
                .eq(AgentTask::getSurveyContentId, surveyContentId)
                .in(AgentTask::getStatus, List.of(
                        AgentTaskStatus.INIT.getCode(),
                        AgentTaskStatus.RUNNING.getCode()
                ))) > 0;
    }
}
