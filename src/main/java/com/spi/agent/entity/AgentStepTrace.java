package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent执行轨迹表实体。
 *
 * <p>对应agent_step_trace表，每个Workflow节点执行完成后写入一条记录，便于排查耗时、异常和中间结果。</p>
 */
@Data
@TableName("agent_step_trace")
public class AgentStepTrace {

    /**
     * 主键ID。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Agent任务ID。
     */
    private String taskId;

    /**
     * 节点名称，例如OcrNode、ReviewNode。
     */
    private String stepName;

    /**
     * 节点顺序，当前由Python Agent上报时可选填写。
     */
    private Integer stepOrder;

    /**
     * 节点状态，SUCCESS/FAILED/SKIPPED。
     */
    private String status;

    /**
     * 输入摘要，避免记录完整敏感资料。
     */
    private String inputSummary;

    /**
     * 输出摘要，避免记录完整OCR文本和模型Prompt。
     */
    private String outputSummary;

    /**
     * 节点耗时，单位毫秒。
     */
    private Long costTimeMs;

    /**
     * 节点当前重试次数。
     */
    private Integer retryCount;

    /**
     * 错误编码。
     */
    private String errorCode;

    /**
     * 错误信息。
     */
    private String errorMessage;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;
}
