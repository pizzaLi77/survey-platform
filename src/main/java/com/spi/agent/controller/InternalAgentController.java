package com.spi.agent.controller;

import com.spi.agent.dto.AgentCallbackRequest;
import com.spi.agent.dto.AgentStepTraceRequest;
import com.spi.agent.dto.AgentTaskContextResponse;
import com.spi.agent.dto.AgentTaskImagesResponse;
import com.spi.agent.dto.ApiResponse;
import com.spi.agent.service.AgentCallbackService;
import com.spi.agent.service.AgentTaskService;
import com.spi.agent.service.SurveyContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/agent/tasks")
public class InternalAgentController {
    @Autowired
    private SurveyContextService surveyContextService;

    @Autowired
    private AgentTaskService taskService;

    @Autowired
    private AgentCallbackService callbackService;

    @GetMapping("/{taskId}/context")
    public AgentTaskContextResponse context(@PathVariable String taskId) {
        return surveyContextService.getContext(taskId);
    }

    @GetMapping("/{taskId}/images")
    public AgentTaskImagesResponse images(@PathVariable String taskId) {
        return surveyContextService.getImages(taskId);
    }

    @PostMapping("/{taskId}/running")
    public ApiResponse<Void> running(@PathVariable String taskId) {
        taskService.markRunning(taskId);
        return ApiResponse.ok("ok", null);
    }

    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancel(@PathVariable String taskId) {
        taskService.cancel(taskId);
        return ApiResponse.ok("ok", null);
    }

    @PostMapping("/{taskId}/steps")
    public ApiResponse<Void> steps(@PathVariable String taskId, @RequestBody AgentStepTraceRequest request) {
        callbackService.recordStep(taskId, request);
        return ApiResponse.ok("ok", null);
    }

    @PostMapping("/{taskId}/callback")
    public ApiResponse<Void> callback(@PathVariable String taskId, @RequestBody AgentCallbackRequest request) {
        callbackService.callback(taskId, request);
        return ApiResponse.ok("ok", null);
    }
}
