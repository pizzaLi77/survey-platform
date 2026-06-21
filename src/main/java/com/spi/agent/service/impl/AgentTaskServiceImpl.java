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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Agent任务服务实现。
 */
@Service
public class AgentTaskServiceImpl extends ServiceImpl<AgentTaskMapper, AgentTask> implements AgentTaskService {
    private static final DateTimeFormatter MESSAGE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private AgentTaskProducer producer;

    @Autowired
    private WebSocketNotifyService notifyService;

    @Override
    public AgentSubmitResponse submit(AgentSubmitRequest request) {
        if (request == null || !StringUtils.hasText(request.surveyContentId())) {
            throw new IllegalArgumentException("surveyContentId is required");
        }
        if (existsActiveTask(request.surveyContentId())) {
            throw new IllegalStateException("surveyContentId has active agent task");
        }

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
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), "调查结论正在生成中");
        return new AgentSubmitResponse(task.getTaskId());
    }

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

    @Override
    public void cancel(String taskId) {
        AgentTask task = getByTaskIdRequired(taskId);
        LocalDateTime now = LocalDateTime.now();
        task.setStatus(AgentTaskStatus.CANCELED.getCode());
        task.setFinishTime(now);
        task.setUpdateTime(now);
        updateById(task);
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), "调查结论生成已取消");
    }

    @Override
    public AgentTask getByTaskIdRequired(String taskId) {
        AgentTask task = lambdaQuery().eq(AgentTask::getTaskId, taskId).one();
        if (task == null) {
            throw new IllegalArgumentException("Agent task not found: " + taskId);
        }
        return task;
    }

    private boolean existsActiveTask(String surveyContentId) {
        return count(new LambdaQueryWrapper<AgentTask>()
                .eq(AgentTask::getSurveyContentId, surveyContentId)
                .in(AgentTask::getStatus, List.of(
                        AgentTaskStatus.INIT.getCode(),
                        AgentTaskStatus.RUNNING.getCode()
                ))) > 0;
    }
}
