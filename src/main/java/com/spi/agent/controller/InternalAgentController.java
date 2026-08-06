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

/**
 * Python Agent 调用的 Java 内部接口。
 *
 * <p>该控制器只服务 Agent Runtime，不对公网暴露。Python 通过这些接口读取任务上下文、
 * 影像列表、上报节点轨迹、查询取消状态并回调最终结果。</p>
 */
@RestController
@RequestMapping("/internal/agent/tasks")
public class InternalAgentController {
    @Autowired
    private SurveyContextService surveyContextService;

    @Autowired
    private AgentTaskService taskService;

    @Autowired
    private AgentCallbackService callbackService;

    /**
     * 查询任务上下文和保单信息。
     *
     * @param taskId Agent 任务 ID
     * @return 任务上下文
     */
    @GetMapping("/{taskId}/context")
    public AgentTaskContextResponse context(@PathVariable String taskId) {
        return surveyContextService.getContext(taskId);
    }

    /**
     * 查询任务关联的调查影像列表。
     *
     * @param taskId Agent 任务 ID
     * @return 影像列表
     */
    @GetMapping("/{taskId}/images")
    public AgentTaskImagesResponse images(@PathVariable String taskId) {
        return surveyContextService.getImages(taskId);
    }

    /**
     * 将任务标记为执行中。
     *
     * @param taskId Agent 任务 ID
     * @return 统一响应
     */
    @PostMapping("/{taskId}/running")
    public ApiResponse<Void> running(@PathVariable String taskId) {
        taskService.markRunning(taskId);
        return ApiResponse.ok("ok", null);
    }

    /**
     * 取消任务。
     *
     * @param taskId Agent 任务 ID
     * @return 统一响应
     */
    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancel(@PathVariable String taskId) {
        taskService.cancel(taskId);
        return ApiResponse.ok("ok", null);
    }

    /**
     * 查询任务是否已经取消。
     *
     * @param taskId Agent 任务 ID
     * @return true 表示任务已取消
     */
    @GetMapping("/{taskId}/cancel")
    public ApiResponse<Boolean> isCanceled(@PathVariable String taskId) {
        return ApiResponse.ok("ok", taskService.isCanceled(taskId));
    }

    /**
     * 记录 Python Agent 单个节点执行轨迹。
     *
     * @param taskId Agent 任务 ID
     * @param request 节点轨迹请求
     * @return 统一响应
     */
    @PostMapping("/{taskId}/steps")
    public ApiResponse<Void> steps(@PathVariable String taskId, @RequestBody AgentStepTraceRequest request) {
        callbackService.recordStep(taskId, request);
        return ApiResponse.ok("ok", null);
    }

    /**
     * 接收 Python Agent 最终回调结果。
     *
     * @param taskId Agent 任务 ID
     * @param request 最终回调请求
     * @return 统一响应
     */
    @PostMapping("/{taskId}/callback")
    public ApiResponse<Void> callback(@PathVariable String taskId, @RequestBody AgentCallbackRequest request) {
        callbackService.callback(taskId, request);
        return ApiResponse.ok("ok", null);
    }
}
