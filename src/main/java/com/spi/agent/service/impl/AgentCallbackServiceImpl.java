package com.spi.agent.service.impl;

import com.spi.agent.dto.AgentCallbackRequest;
import com.spi.agent.dto.AgentStepTraceRequest;
import com.spi.agent.entity.AgentStepTrace;
import com.spi.agent.entity.AgentTask;
import com.spi.agent.entity.AgentTaskStatus;
import com.spi.agent.mapper.AgentStepTraceMapper;
import com.spi.agent.service.AgentCallbackService;
import com.spi.agent.service.AgentTaskService;
import com.spi.agent.service.WebSocketNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Agent回调服务实现。
 */
@Service
public class AgentCallbackServiceImpl implements AgentCallbackService {
    private static final Set<String> FINISH_STATUS = Set.of(
            AgentTaskStatus.SUCCESS.getCode(),
            AgentTaskStatus.FAILED.getCode(),
            AgentTaskStatus.MANUAL_REVIEW.getCode(),
            AgentTaskStatus.CANCELED.getCode()
    );

    @Autowired
    private AgentTaskService taskService;

    @Autowired
    private AgentStepTraceMapper stepTraceMapper;

    @Autowired
    private WebSocketNotifyService notifyService;

    @Override
    public void recordStep(String taskId, AgentStepTraceRequest request) {
        taskService.getByTaskIdRequired(taskId);

        AgentStepTrace trace = new AgentStepTrace();
        trace.setTaskId(taskId);
        trace.setStepName(request.stepName());
        trace.setStatus(request.status());
        trace.setInputSummary(request.inputSummary());
        trace.setOutputSummary(request.outputSummary());
        trace.setCostTimeMs(request.costTimeMs());
        trace.setRetryCount(request.retryCount());
        trace.setErrorMessage(request.errorMessage());
        trace.setCreateTime(LocalDateTime.now());
        stepTraceMapper.insert(trace);
    }

    @Override
    public void callback(String taskId, AgentCallbackRequest request) {
        AgentTask task = taskService.getByTaskIdRequired(taskId);
        if (AgentTaskStatus.SUCCESS.getCode().equals(task.getStatus())
                && AgentTaskStatus.SUCCESS.getCode().equals(request.status())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        task.setStatus(request.status());
        task.setFinalConclusion(request.finalConclusion());
        task.setErrorMessage(request.errorMessage());
        task.setUpdateTime(now);
        if (FINISH_STATUS.contains(request.status())) {
            task.setFinishTime(now);
        }
        if (request.reviewResult() != null) {
            task.setReviewPassed(request.reviewResult().passed());
            task.setReviewScore(request.reviewResult().score());
        }
        taskService.updateById(task);

        String message = AgentTaskStatus.SUCCESS.getCode().equals(request.status())
                ? "调查结论生成成功"
                : request.errorMessage();
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), message);
    }
}
