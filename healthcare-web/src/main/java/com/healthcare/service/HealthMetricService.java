package com.healthcare.service;

import com.healthcare.entity.HealthMetric;
import com.healthcare.repository.HealthMetricRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class HealthMetricService {
    private final HealthMetricRepository healthMetricRepository;

    public HealthMetricService(HealthMetricRepository healthMetricRepository) {
        this.healthMetricRepository = healthMetricRepository;
    }

    public List<HealthMetric> findAll() {
        return healthMetricRepository.findAll();
    }

    public HealthMetric findById(Long id) {
        return healthMetricRepository.findById(id).orElseThrow();
    }

    public HealthMetric save(HealthMetric healthMetric) {
        return healthMetricRepository.save(healthMetric);
    }

    public void deleteById(Long id) {
        healthMetricRepository.deleteById(id);
    }

    public long count() {
        return healthMetricRepository.count();
    }
}
