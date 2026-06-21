package com.spi.agent.dto;

public record AgentTaskContextResponse(
        String taskId,
        String surveyContentId,
        String insuredName,
        PolicyInfoResponse policyInfo,
        String status
) {
}
