package com.healthcare.repository;

import com.healthcare.entity.HealthMetric;
import com.healthcare.entity.Patient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthMetricRepository extends JpaRepository<HealthMetric, Long> {
    List<HealthMetric> findByPatientOrderByMeasuredAtDesc(Patient patient);

    List<HealthMetric> findByMeasuredAtGreaterThanEqual(LocalDate measuredAt);

    Optional<HealthMetric> findFirstByPatientOrderByMeasuredAtDescIdDesc(Patient patient);
}

