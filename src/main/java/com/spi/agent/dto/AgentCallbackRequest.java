package com.spi.agent.dto;

import java.util.List;

/**
 * Python Agent 最终回调请求。
 *
 * @param taskId Agent 任务 ID
 * @param status 最终任务状态
 * @param finalConclusion 最终调查结论
 * @param ocrResults OCR 识别结果列表
 * @param medicalRecords 病例结构化结果列表
 * @param evidenceList 证据链列表
 * @param reviewResult Review Agent 质检结果
 * @param errorMessage 失败或转人工时的错误信息
 */
public record AgentCallbackRequest(
        String taskId,
        String status,
        String finalConclusion,
        List<OcrResultDto> ocrResults,
        List<MedicalRecordDto> medicalRecords,
        List<EvidenceItemDto> evidenceList,
        ReviewResultDto reviewResult,
        String errorMessage
) {
}
