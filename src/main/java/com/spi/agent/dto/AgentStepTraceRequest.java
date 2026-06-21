package com.spi.agent.dto;

public record AgentStepTraceRequest(
        String stepName,
        String status,
        String inputSummary,
        String outputSummary,
        Long costTimeMs,
        Integer retryCount,
        String errorMessage
) {
}
