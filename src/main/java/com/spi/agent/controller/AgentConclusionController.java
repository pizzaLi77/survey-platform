package com.spi.agent.controller;

import com.spi.agent.dto.AgentSubmitRequest;
import com.spi.agent.dto.AgentSubmitResponse;
import com.spi.agent.dto.ApiResponse;
import com.spi.agent.service.AgentTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 调查结论Agent前端接口。
 */
@RestController
@RequestMapping("/api/survey/conclusion/agent")
public class AgentConclusionController {
    @Autowired
    private AgentTaskService taskService;

    /**
     * 提交自动生成调查结论任务。
     *
     * @param request 提交请求
     * @return Agent任务ID
     */
    @PostMapping("/submit")
    public ApiResponse<AgentSubmitResponse> submit(@RequestBody AgentSubmitRequest request) {
        return ApiResponse.ok("调查结论正在生成中，请稍后", taskService.submit(request));
    }
}
