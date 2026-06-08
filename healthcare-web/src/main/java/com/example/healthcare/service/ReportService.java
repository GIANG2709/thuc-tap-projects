package com.example.healthcare.service;

import com.example.healthcare.model.HealthMetric;
import com.example.healthcare.model.Patient;
import com.example.healthcare.model.Prescription;
import com.example.healthcare.repository.HealthMetricRepository;
import com.example.healthcare.repository.PatientRepository;
import com.example.healthcare.repository.PrescriptionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final PatientRepository patientRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final PrescriptionRepository prescriptionRepository;

    public ReportService(
            PatientRepository patientRepository,
            HealthMetricRepository healthMetricRepository,
            PrescriptionRepository prescriptionRepository) {
        this.patientRepository = patientRepository;
        this.healthMetricRepository = healthMetricRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    public List<PatientBmiReport> topPatientsByLatestBmi(int limit) {
        return patientRepository.findAll().stream()
                .map(patient -> healthMetricRepository.findFirstByPatientOrderByMeasuredAtDescIdDesc(patient)
                        .map(metric -> new PatientBmiReport(patient, metric, metric.getBmi()))
                        .orElse(null))
                .filter(item -> item != null)
                .sorted(Comparator.comparing(PatientBmiReport::bmi).reversed())
                .limit(limit)
                .toList();
    }

    public BloodPressureRatio highBloodPressureRatioLast14Days() {
        LocalDate fromDate = LocalDate.now().minusDays(13);
        List<HealthMetric> metrics = healthMetricRepository.findByMeasuredAtGreaterThanEqual(fromDate);
        long highCount = metrics.stream().filter(HealthMetric::isHighBloodPressure).count();
        BigDecimal ratio = metrics.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(highCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(metrics.size()), 1, RoundingMode.HALF_UP);
        return new BloodPressureRatio(metrics.size(), highCount, ratio, fromDate, LocalDate.now());
    }

    public List<Prescription> activePrescriptionsToday() {
        LocalDate today = LocalDate.now();
        return prescriptionRepository.findByStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByEndDateAsc(today, today);
    }

    public record PatientBmiReport(Patient patient, HealthMetric latestMetric, BigDecimal bmi) {
    }

    public record BloodPressureRatio(int totalMeasurements, long highMeasurements, BigDecimal percentage,
                                     LocalDate fromDate, LocalDate toDate) {
    }
}
