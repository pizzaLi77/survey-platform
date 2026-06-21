package com.spi.agent.dto;

import java.util.List;

public record ReviewResultDto(
        Boolean passed,
        Integer score,
        List<String> problems,
        String suggestion
) {
}
