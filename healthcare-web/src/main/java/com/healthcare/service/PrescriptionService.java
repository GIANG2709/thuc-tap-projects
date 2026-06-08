package com.healthcare.service;

import com.healthcare.entity.Prescription;
import com.healthcare.repository.PrescriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public List<Prescription> findAll() {
        return prescriptionRepository.findAll();
    }

    public Prescription findById(Long id) {
        return prescriptionRepository.findById(id).orElseThrow();
    }

    public Prescription save(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    public void deleteById(Long id) {
        prescriptionRepository.deleteById(id);
    }

    public long count() {
        return prescriptionRepository.count();
    }
}
