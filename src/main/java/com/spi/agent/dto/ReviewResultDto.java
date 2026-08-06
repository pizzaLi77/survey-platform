package com.spi.agent.dto;

import java.util.List;

/**
 * Python Agent 回调的 Review 质检结果。
 *
 * @param passed Review Agent 是否判定通过
 * @param score Review Agent 质检分数
 * @param problems Review Agent 发现的问题列表
 * @param suggestion Review Agent 给出的修改建议
 */
public record ReviewResultDto(
        Boolean passed,
        Integer score,
        List<String> problems,
        String suggestion
) {
}
