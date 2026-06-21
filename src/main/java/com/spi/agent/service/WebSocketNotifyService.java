package com.spi.agent.service;

/**
 * WebSocket通知服务接口。
 */
public interface WebSocketNotifyService {

    /**
     * 向前端推送Agent任务状态。
     *
     * @param websocketKey 前端WebSocket连接标识
     * @param taskId Agent任务ID
     * @param status 任务状态
     * @param message 推送消息
     */
    void notify(String websocketKey, String taskId, String status, String message);
}
