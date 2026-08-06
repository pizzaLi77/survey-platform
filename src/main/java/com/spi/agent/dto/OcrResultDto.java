package com.spi.agent.dto;

/**
 * Python Agent 回调的单张影像 OCR 结果。
 *
 * @param imageId 影像 ID
 * @param imageName 影像名称
 * @param ocrText OCR 识别出的文本
 * @param confidence OCR 置信度，取值通常为 0 到 1
 * @param status 单张影像识别状态，例如 SUCCESS 或 FAILED
 * @param errorMessage 单张影像识别失败时的错误信息
 */
public record OcrResultDto(
        String imageId,
        String imageName,
        String ocrText,
        Double confidence,
        String status,
        String errorMessage
) {
}
