package com.spi.agent.dto;

/**
 * Java 内部接口返回给 Python Agent 的保单信息。
 *
 * @param policyNo 保单号
 * @param effectiveDate 保单生效日，格式 yyyy-MM-dd
 * @param insuredName 被保险人姓名
 */
public record PolicyInfoResponse(
        String policyNo,
        String effectiveDate,
        String insuredName
) {
}
