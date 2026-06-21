package com.spi.agent.dto;

public record ImageInfoResponse(
        String imageId,
        String imageName,
        String imageUrl
) {
}
