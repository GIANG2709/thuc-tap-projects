package com.example.healthcare.repository;

import com.example.healthcare.model.HealthMetric;
import com.example.healthcare.model.Patient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthMetricRepository extends JpaRepository<HealthMetric, Long> {
    List<HealthMetric> findByPatientOrderByMeasuredAtDesc(Patient patient);

    List<HealthMetric> findByMeasuredAtGreaterThanEqual(LocalDate measuredAt);

    Optional<HealthMetric> findFirstByPatientOrderByMeasuredAtDescIdDesc(Patient patient);
}
