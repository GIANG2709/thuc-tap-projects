package com.healthcare.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PatientBmiResponse(
        Long patientId,
        String patientName,
        LocalDate latestMeasuredAt,
        BigDecimal bmi) {
}
