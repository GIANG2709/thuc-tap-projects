package com.example.healthcare.config;

import com.example.healthcare.model.Patient;
import com.example.healthcare.repository.PatientRepository;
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
