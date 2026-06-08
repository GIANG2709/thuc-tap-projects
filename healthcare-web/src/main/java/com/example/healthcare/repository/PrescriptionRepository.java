package com.example.healthcare.repository;

import com.example.healthcare.model.Prescription;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByEndDateAsc(LocalDate start, LocalDate end);
}
