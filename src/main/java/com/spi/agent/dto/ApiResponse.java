package com.spi.agent.dto;

/**
 * 控制器统一响应对象。
 *
 * @param code 响应码，200 表示成功
 * @param message 响应消息
 * @param data 响应数据
 * @param <T> 响应数据类型
 */
public record ApiResponse<T>(int code, String message, T data) {
    /**
     * 构建成功响应。
     *
     * @param message 成功消息
     * @param data 响应数据
     * @param <T> 响应数据类型
     * @return 成功响应对象
     */
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(200, message, data);
    }

    /**
     * 构建失败响应。
     *
     * @param message 失败消息
     * @param <T> 响应数据类型
     * @return 失败响应对象
     */
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(500, message, null);
    }
}
