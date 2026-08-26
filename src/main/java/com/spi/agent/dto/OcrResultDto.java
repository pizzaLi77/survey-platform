package com.spi.agent.dto;

import java.util.List;

/**
 * Python Agent 回调的单张影像 OCR 结果。
 *
 * @param imageId 影像 ID
 * @param imageName 影像名称
 * @param ocrText OCR 识别出的完整文本
 * @param confidence 整张影像 OCR 平均置信度，统一转换为 0 到 1
 * @param status 单张影像识别状态：SUCCESS、LOW_CONFIDENCE 或 FAILED
 * @param errorCode OCR 失败或低置信度时的错误码
 * @param errorMessage OCR 失败或低置信度时的错误说明
 * @param blocks OCR 文本块列表，保存字段证据定位需要的页码、坐标和置信度
 */
public record OcrResultDto(
        String imageId,
        String imageName,
        String ocrText,
        Double confidence,
        String status,
        String errorCode,
        String errorMessage,
        List<OcrTextBlockDto> blocks
) {
}
