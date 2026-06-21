package com.spi.agent.dto;

public record AgentSubmitRequest(
        String surveyContentId,
        String conclusionType,
        String websocketKey
) {
}
