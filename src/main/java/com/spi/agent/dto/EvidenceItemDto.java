package com.spi.agent.dto;

import java.util.List;

/**
 * Python Agent 回调的字段级证据链条目。
 *
 * @param fieldName 被证据支撑的结构化字段名称
 * @param fieldValue 从病历中抽取出的字段值
 * @param evidenceText 支撑字段值的 OCR 原文片段
 * @param sourceImageId 证据来源影像 ID
 * @param sourceBlockId 证据来源 OCR 文本块 ID
 * @param sourcePageNumber 证据所在页码，从 1 开始
 * @param boundingBox 证据文本块在原图中的坐标，顺序为 left、top、right、bottom
 * @param confidence 证据文本块的 OCR 置信度，取值为 0 到 1
 */
public record EvidenceItemDto(
        String fieldName,
        String fieldValue,
        String evidenceText,
        String sourceImageId,
        String sourceBlockId,
        Integer sourcePageNumber,
        List<Integer> boundingBox,
        Double confidence
) {
}
