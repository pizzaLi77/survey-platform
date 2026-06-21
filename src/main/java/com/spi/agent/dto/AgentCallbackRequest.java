package com.spi.agent.dto;

import java.util.List;

public record AgentCallbackRequest(
        String taskId,
        String status,
        String finalConclusion,
        List<MedicalRecordDto> medicalRecords,
        List<EvidenceItemDto> evidenceList,
        ReviewResultDto reviewResult,
        String errorMessage
) {
}
