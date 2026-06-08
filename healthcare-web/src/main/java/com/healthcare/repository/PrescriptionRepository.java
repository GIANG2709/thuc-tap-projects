package com.healthcare.repository;

import com.healthcare.entity.Prescription;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByEndDateAsc(LocalDate start, LocalDate end);
}

