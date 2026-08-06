package com.spi.agent.dto;

/**
 * Java 投递给 Python Agent 的 RocketMQ 任务消息。
 *
 * @param taskId Agent 任务 ID
 * @param surveyContentId 调查内容 ID
 * @param websocketKey 前端 WebSocket 连接标识
 * @param conclusionType 结论类型
 * @param bizType 业务类型，当前默认为 CLAIM
 * @param callbackUrl Python Agent 执行完成后的 Java 回调地址
 * @param traceId 链路追踪 ID
 * @param createTime 消息创建时间
 */
public record AgentTaskMessage(
        String taskId,
        String surveyContentId,
        String websocketKey,
        String conclusionType,
        String bizType,
        String callbackUrl,
        String traceId,
        String createTime
) {
}
