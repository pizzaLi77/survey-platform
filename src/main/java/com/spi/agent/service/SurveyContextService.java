package com.spi.agent.service;

import com.spi.agent.dto.AgentTaskContextResponse;
import com.spi.agent.dto.AgentTaskImagesResponse;

/**
 * 调查业务上下文服务接口。
 */
public interface SurveyContextService {

    /**
     * 查询Python Agent执行所需的任务上下文。
     *
     * @param taskId Agent任务ID
     * @return 任务上下文
     */
    AgentTaskContextResponse getContext(String taskId);

    /**
     * 查询任务对应的调查影像列表。
     *
     * @param taskId Agent任务ID
     * @return 影像列表
     */
    AgentTaskImagesResponse getImages(String taskId);
}
