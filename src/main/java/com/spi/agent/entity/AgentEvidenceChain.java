package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Agent 证据链实体。
 *
 * <p>对应 agent_evidence_chain 表，用于保存结论字段和 OCR 原文证据之间的映射关系。
 * 该表支撑 AI 结论的可追溯、可审计和人工复核。</p>
 */
@Data
@TableName("agent_evidence_chain")
public class AgentEvidenceChain {
    /**
     * 主键 ID。
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Agent 任务 ID，对应 agent_task.task_id。
     */
    private String taskId;

    /**
     * 调查内容 ID，用于和业务调查记录关联。
     */
    private String surveyContentId;

    /**
     * 被证据支撑的结构化字段名，例如 hospitalName 或 diagnosis。
     */
    private String fieldName;

    /**
     * 字段值，即 Agent 抽取或生成出的结论事实。
     */
    private String fieldValue;

    /**
     * 支撑字段值的 OCR 原文片段。
     */
    private String evidenceText;

    /**
     * 证据来源影像 ID。
     */
    private String sourceImageId;

    /**
     * 证据来源 OCR 文本块 ID，用于定位到识别结果中的具体文本块。
     */
    private String sourceBlockId;

    /**
     * 证据文本块所在页码，从 1 开始。
     */
    private Integer sourcePageNumber;

    /**
     * 证据文本块坐标 JSON，顺序为 left、top、right、bottom。
     */
    private String boundingBox;

    /**
     * 证据来源病例记录 ID；回调阶段尚未建立记录主键映射时允许为空。
     */
    private Long sourceRecordId;

    /**
     * 证据置信度，取值通常为 0 到 1。
     */
    private BigDecimal confidence;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;
}
