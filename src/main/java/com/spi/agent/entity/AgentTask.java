package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent任务表实体。
 *
 * <p>对应agent_task表，用于记录一次调查结论生成任务的生命周期、回调结果和Review质检摘要。</p>
 */
@Data
@TableName("agent_task")
public class AgentTask {

    /**
     * 主键ID。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Agent任务ID，对外流转的业务唯一标识。
     */
    private String taskId;

    /**
     * 调查内容ID。
     */
    private String surveyContentId;

    /**
     * 结论类型，例如SMALL_CONCLUSION。
     */
    private String conclusionType;

    /**
     * 业务类型，当前默认CLAIM。
     */
    private String bizType;

    /**
     * 前端WebSocket连接标识，用于生成完成后推送结果。
     */
    private String websocketKey;

    /**
     * 任务状态，取值见AgentTaskStatus.code。
     */
    private String status;

    /**
     * 当前任务已重试次数。
     */
    private Integer retryCount;

    /**
     * 最大重试次数。
     */
    private Integer maxRetryCount;

    /**
     * 模型编码，后续接真实LLM时记录具体模型。
     */
    private String modelCode;

    /**
     * Agent版本，用于后续灰度和结果追溯。
     */
    private String agentVersion;

    /**
     * 链路追踪ID。
     */
    private String traceId;

    /**
     * 最终调查结论。
     */
    private String finalConclusion;

    /**
     * Review Agent质检分数。
     */
    private Integer reviewScore;

    /**
     * Review Agent是否通过。
     */
    private Boolean reviewPassed;

    /**
     * 错误编码。
     */
    private String errorCode;

    /**
     * 错误信息。
     */
    private String errorMessage;

    /**
     * 提交人ID，当前Demo暂未接登录态。
     */
    private String submitUserId;

    /**
     * 任务开始执行时间。
     */
    private LocalDateTime startTime;

    /**
     * 任务完成时间。
     */
    private LocalDateTime finishTime;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;
}
