package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Agent 病例结构化结果实体。
 *
 * <p>对应 agent_medical_record 表，用于保存 Python Agent 从 OCR 文本中抽取出的就诊记录。
 * 这些字段会参与保单生效日前后比对和最终调查结论生成。</p>
 */
@Data
@TableName("agent_medical_record")
public class AgentMedicalRecord {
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
     * 医院名称。
     */
    private String hospitalName;

    /**
     * 就诊类型，例如门诊、住院或急诊。
     */
    private String visitType;

    /**
     * 就诊开始日期。
     */
    private LocalDate visitDateStart;

    /**
     * 就诊结束日期，门诊场景可与开始日期一致或为空。
     */
    private LocalDate visitDateEnd;

    /**
     * 就诊科室。
     */
    private String department;

    /**
     * 诊断结果。
     */
    private String diagnosis;

    /**
     * 主诉内容。
     */
    private String chiefComplaint;

    /**
     * 现病史内容。
     */
    private String presentIllness;

    /**
     * 既往史内容。
     */
    private String pastHistory;

    /**
     * 家族史内容。
     */
    private String familyHistory;

    /**
     * 就诊时间相对保单生效日的判断结果，例如 BEFORE_POLICY 或 AFTER_POLICY。
     */
    private String beforeOrAfterPolicy;

    /**
     * 支撑该病例结构化结果的 OCR 原文片段。
     */
    private String evidenceText;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;
}
