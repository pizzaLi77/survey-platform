package com.spi.agent.dto;

public record AgentTaskMessage(
        String taskId,
        String surveyContentId,
        String websocketKey,
        String conclusionType,
        String bizType,
        String callbackUrl,
        String traceId,
        String createTime
) {
}
