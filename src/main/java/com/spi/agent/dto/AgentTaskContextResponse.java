package com.spi.agent.dto;

/**
 * Java 内部接口返回给 Python Agent 的任务上下文。
 *
 * @param taskId Agent 任务 ID
 * @param surveyContentId 调查内容 ID
 * @param insuredName 被保险人姓名
 * @param policyInfo 保单信息
 * @param status 当前任务状态
 */
public record AgentTaskContextResponse(
        String taskId,
        String surveyContentId,
        String insuredName,
        PolicyInfoResponse policyInfo,
        String status
) {
}
