package com.spi.agent.dto;

import java.util.List;

/**
 * Python Agent 回调的 OCR 文本块。
 *
 * @param blockId OCR 文本块唯一标识，用于字段级证据追溯
 * @param pageNumber 文本块所在页码，从 1 开始
 * @param text OCR 识别出的文本块原文
 * @param confidence 文本块置信度，统一转换为 0 到 1
 * @param boundingBox 文本块在原图中的坐标，顺序为 left、top、right、bottom
 */
public record OcrTextBlockDto(
        String blockId,
        Integer pageNumber,
        String text,
        Double confidence,
        List<Integer> boundingBox
) {
}
