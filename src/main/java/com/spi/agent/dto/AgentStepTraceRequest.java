package com.spi.agent.dto;

/**
 * Python Agent 节点执行轨迹上报请求。
 *
 * @param stepName 节点名称，例如 OcrNode 或 ReviewNode
 * @param status 节点执行状态，例如 SUCCESS 或 FAILED
 * @param inputSummary 节点输入摘要，避免记录完整敏感信息
 * @param outputSummary 节点输出摘要，避免记录完整 OCR 文本或 Prompt
 * @param costTimeMs 节点耗时，单位毫秒
 * @param retryCount 节点当前重试次数
 * @param errorMessage 节点失败时的错误信息
 */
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
