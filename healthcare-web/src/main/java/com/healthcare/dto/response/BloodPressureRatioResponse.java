package com.healthcare.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BloodPressureRatioResponse(
        int totalMeasurements,
        long highMeasurements,
        BigDecimal percentage,
        LocalDate fromDate,
        LocalDate toDate) {
}
