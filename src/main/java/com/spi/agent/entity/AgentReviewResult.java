package com.spi.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent Review 质检结果实体。
 *
 * <p>对应 agent_review_result 表，用于保存 Review Agent 对最终调查结论的质检分数、
 * 是否通过、问题清单和原始响应，便于后续复盘模型判断依据。</p>
 */
@Data
@TableName("agent_review_result")
public class AgentReviewResult {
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
     * Review Agent 是否判定通过。
     */
    private Boolean passed;

    /**
     * Review Agent 质检分数，分数越高表示结论越可靠。
     */
    private Integer score;

    /**
     * Review Agent 发现的问题清单，JSON 字符串格式保存。
     */
    private String problems;

    /**
     * Review Agent 给出的修改建议。
     */
    private String suggestion;

    /**
     * Review Agent 原始响应 JSON，用于排查和审计。
     */
    private String rawResponse;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createTime;
}
