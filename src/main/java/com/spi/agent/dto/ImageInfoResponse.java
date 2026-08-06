package com.spi.agent.dto;

/**
 * Java 内部接口返回给 Python Agent 的影像信息。
 *
 * @param imageId 影像 ID
 * @param imageName 影像名称
 * @param imageUrl 影像访问地址或存储地址
 */
public record ImageInfoResponse(
        String imageId,
        String imageName,
        String imageUrl
) {
}
