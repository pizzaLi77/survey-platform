package com.spi.agent.controller;

import com.spi.agent.dto.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Agent模块异常处理器。
 */
@RestControllerAdvice(assignableTypes = {
        AgentConclusionController.class,
        InternalAgentController.class
})
public class AgentExceptionHandler {

    /**
     * 处理业务参数异常。
     *
     * @param exception 参数或状态异常
     * @return 统一响应
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ApiResponse<Void> handleIllegalArgument(RuntimeException exception) {
        return ApiResponse.fail(exception.getMessage());
    }
}
