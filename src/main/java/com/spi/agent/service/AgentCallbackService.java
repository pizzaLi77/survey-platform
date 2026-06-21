package com.spi.agent.service;

import com.spi.agent.dto.AgentCallbackRequest;
import com.spi.agent.dto.AgentStepTraceRequest;

/**
 * Agent回调服务接口。
 */
public interface AgentCallbackService {

    /**
     * 记录Agent节点执行轨迹。
     *
     * @param taskId Agent任务ID
     * @param request 节点轨迹请求
     */
    void recordStep(String taskId, AgentStepTraceRequest request);

    /**
     * 处理Python Agent最终回调。
     *
     * @param taskId Agent任务ID
     * @param request 回调请求
     */
    void callback(String taskId, AgentCallbackRequest request);
}
