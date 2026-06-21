package com.spi.agent.dto;

public record PolicyInfoResponse(
        String policyNo,
        String effectiveDate,
        String insuredName
) {
}
