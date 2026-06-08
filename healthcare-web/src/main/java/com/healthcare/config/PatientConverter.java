package com.healthcare.config;

import com.healthcare.entity.Patient;
import com.healthcare.repository.PatientRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class PatientConverter implements Converter<String, Patient> {
    private final PatientRepository patientRepository;

    public PatientConverter(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public Patient convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        return patientRepository.findById(Long.valueOf(source)).orElse(null);
    }
}

