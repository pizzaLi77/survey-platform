package com.spi.agent.dto;

/**
 * Python Agent 回调的病例结构化结果。
 *
 * @param hospitalName 医院名称
 * @param visitType 就诊类型，例如门诊、住院或急诊
 * @param visitDateStart 就诊开始日期，格式 yyyy-MM-dd
 * @param visitDateEnd 就诊结束日期，格式 yyyy-MM-dd
 * @param department 就诊科室
 * @param diagnosis 诊断结果
 * @param chiefComplaint 主诉内容
 * @param presentIllness 现病史内容
 * @param pastHistory 既往史内容
 * @param familyHistory 家族史内容
 * @param beforeOrAfterPolicy 就诊时间相对保单生效日的判断结果
 * @param evidenceText 支撑结构化结果的 OCR 原文片段
 */
public record MedicalRecordDto(
        String hospitalName,
        String visitType,
        String visitDateStart,
        String visitDateEnd,
        String department,
        String diagnosis,
        String chiefComplaint,
        String presentIllness,
        String pastHistory,
        String familyHistory,
        String beforeOrAfterPolicy,
        String evidenceText
) {
}
