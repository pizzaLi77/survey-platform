package com.spi.agent.dto;

/**
 * 前端提交调查结论生成任务请求。
 *
 * @param surveyContentId 调查内容 ID
 * @param conclusionType 结论类型，未传时默认 SMALL_CONCLUSION
 * @param websocketKey 前端 WebSocket 连接标识，用于任务完成后推送结果
 */
public record AgentSubmitRequest(
        String surveyContentId,
        String conclusionType,
        String websocketKey
) {
}
