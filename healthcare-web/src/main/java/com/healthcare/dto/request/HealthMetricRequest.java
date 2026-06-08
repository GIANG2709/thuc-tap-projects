package com.healthcare.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HealthMetricRequest(
        Long patientId,
        LocalDate measuredAt,
        BigDecimal heightCm,
        BigDecimal weightKg,
        Integer systolic,
        Integer diastolic,
        Integer heartRate,
        String notes) {
}
