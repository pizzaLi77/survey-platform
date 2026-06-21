package com.spi.agent.dto;

import java.util.List;

public record AgentTaskImagesResponse(
        String taskId,
        List<ImageInfoResponse> images
) {
}
