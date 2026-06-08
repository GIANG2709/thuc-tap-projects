package com.healthcare.dto.request;

import com.healthcare.entity.Gender;
import java.time.LocalDate;

public record PatientRequest(
        String fullName,
        LocalDate dateOfBirth,
        Gender gender,
        String phone,
        String email,
        String address) {
}
