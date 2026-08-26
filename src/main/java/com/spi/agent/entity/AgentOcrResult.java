package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Agent OCR 识别结果实体。
 *
 * <p>对应 agent_ocr_result 表，用于保存每张调查影像的 OCR 文本、置信度和识别状态。
 * 后续排查结论依据时，可以通过 taskId 和 imageId 追溯原始影像文本。</p>
 */
@Data
@TableName("agent_ocr_result")
public class AgentOcrResult {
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
     * 影像 ID，由 Java 业务服务返回给 Python Agent。
     */
    private String imageId;

    /**
     * 影像名称，便于人工排查时识别文件。
     */
    private String imageName;

    /**
     * OCR 识别出的完整文本。
     */
    private String ocrText;

    /**
     * OCR 识别置信度，取值通常为 0 到 1。
     */
    private BigDecimal confidence;

    /**
     * OCR 文本块列表 JSON，包含 blockId、页码、原文、坐标和块级置信度。
     */
    private String blocksJson;

    /**
     * 单张影像 OCR 状态，例如 SUCCESS 或 FAILED。
     */
    private String status;

    /**
     * OCR 失败或低置信度时的错误码。
     */
    private String errorCode;

    /**
     * 单张影像 OCR 失败时的错误信息。
     */
    private String errorMessage;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;
}
