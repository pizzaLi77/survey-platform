package com.spi.agent.dto;

import java.util.List;

/**
 * Java 内部接口返回给 Python Agent 的任务影像列表。
 *
 * @param taskId Agent 任务 ID
 * @param images 调查影像列表
 */
public record AgentTaskImagesResponse(
        String taskId,
        List<ImageInfoResponse> images
) {
}
