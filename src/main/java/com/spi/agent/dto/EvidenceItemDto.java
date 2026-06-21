package com.spi.agent.dto;

public record EvidenceItemDto(
        String fieldName,
        String fieldValue,
        String evidenceText,
        String sourceImageId,
        Double confidence
) {
}
