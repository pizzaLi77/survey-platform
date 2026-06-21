package com.spi.agent.service.impl;

import com.spi.agent.dto.AgentTaskContextResponse;
import com.spi.agent.dto.AgentTaskImagesResponse;
import com.spi.agent.dto.ImageInfoResponse;
import com.spi.agent.dto.PolicyInfoResponse;
import com.spi.agent.entity.AgentTask;
import com.spi.agent.service.AgentTaskService;
import com.spi.agent.service.SurveyContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 调查业务上下文服务实现。
 */
@Service
public class SurveyContextServiceImpl implements SurveyContextService {
    @Autowired
    private AgentTaskService taskService;

    @Override
    public AgentTaskContextResponse getContext(String taskId) {
        AgentTask task = taskService.getByTaskIdRequired(taskId);
        return new AgentTaskContextResponse(
                task.getTaskId(),
                task.getSurveyContentId(),
                "张三",
                new PolicyInfoResponse("P202406010001", "2024-06-01", "张三"),
                task.getStatus()
        );
    }

    @Override
    public AgentTaskImagesResponse getImages(String taskId) {
        AgentTask task = taskService.getByTaskIdRequired(taskId);
        List<ImageInfoResponse> images = List.of(
                new ImageInfoResponse("IMG001", "住院病案首页.jpg", "mock://images/IMG001"),
                new ImageInfoResponse("IMG002", "出院记录.jpg", "mock://images/IMG002")
        );
        return new AgentTaskImagesResponse(task.getTaskId(), images);
    }
}
