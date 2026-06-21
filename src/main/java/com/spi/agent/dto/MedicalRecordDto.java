package com.spi.agent.dto;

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
