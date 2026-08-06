package com.spi.agent.dto;

/**
 * Python Agent 回调的证据链条目。
 *
 * @param fieldName 被证据支撑的字段名
 * @param fieldValue 字段值
 * @param evidenceText 支撑字段值的 OCR 原文片段
 * @param sourceImageId 证据来源影像 ID
 * @param confidence 证据置信度，取值通常为 0 到 1
 */
public record EvidenceItemDto(
        String fieldName,
        String fieldValue,
        String evidenceText,
        String sourceImageId,
        Double confidence
) {
}
