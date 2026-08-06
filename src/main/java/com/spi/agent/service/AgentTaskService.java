package com.spi.agent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.spi.agent.dto.AgentSubmitRequest;
import com.spi.agent.dto.AgentSubmitResponse;
import com.spi.agent.entity.AgentTask;

/**
 * Agent任务服务接口。
 */
public interface AgentTaskService extends IService<AgentTask> {

    /**
     * 提交调查结论生成任务。
     *
     * @param request 提交请求
     * @return 任务ID
     */
    AgentSubmitResponse submit(AgentSubmitRequest request);

    /**
     * 将任务标记为执行中。
     *
     * @param taskId Agent任务ID
     */
    void markRunning(String taskId);

    /**
     * 取消任务。
     *
     * @param taskId Agent任务ID
     */
    void cancel(String taskId);

    /**
     * 判断任务是否已取消。
     *
     * @param taskId Agent任务ID
     * @return true表示任务已取消
     */
    boolean isCanceled(String taskId);

    /**
     * 根据任务ID查询任务，不存在时抛出异常。
     *
     * @param taskId Agent任务ID
     * @return Agent任务
     */
    AgentTask getByTaskIdRequired(String taskId);
}
