package com.spi.agent.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent任务状态。
 *
 * <p>Java服务和Python Agent通过该状态协同任务生命周期：
 * Java负责创建、持久化和对前端推送状态；Python负责执行Workflow并回调最终状态。</p>
 */
@Getter
@AllArgsConstructor
public enum AgentTaskStatus {

    /**
     * 初始化。
     * Java服务已经创建任务并写入agent_task，但Python Agent尚未开始消费和执行。
     */
    INIT("INIT", "初始化"),

    /**
     * 执行中。
     * Python Agent已经开始执行Workflow，任务正在加载资料、OCR、抽取、生成或质检。
     */
    RUNNING("RUNNING", "执行中"),

    /**
     * 执行成功。
     * Python Agent已经生成最终调查结论，Review通过，Java服务已保存结果。
     */
    SUCCESS("SUCCESS", "执行成功"),

    /**
     * 执行失败。
     * 任务遇到不可自动恢复的系统异常，例如Java内部接口失败、模型服务异常或回调失败。
     */
    FAILED("FAILED", "执行失败"),

    /**
     * 可重试失败。
     * 当前失败属于临时异常，例如网络超时、OCR超时或模型返回格式偶发异常，允许再次执行。
     */
    FAILED_RETRYABLE("FAILED_RETRYABLE", "可重试失败"),

    /**
     * 转人工审核。
     * 业务资料缺失、OCR无有效文本、结构化抽取失败或Review质检不通过，需要人工处理。
     */
    MANUAL_REVIEW("MANUAL_REVIEW", "转人工审核"),

    /**
     * 已取消。
     * 用户主动停止生成，Java服务标记取消，Python Agent在节点间检查到取消后终止流程。
     */
    CANCELED("CANCELED", "已取消");

    /**
     * 入库状态编码。
     */
    private final String code;

    /**
     * 状态中文说明。
     */
    private final String description;
}
