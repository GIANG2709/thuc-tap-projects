package com.example.healthcare.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
public class HealthMetric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Vui lòng chọn bệnh nhân")
    @ManyToOne
    private Patient patient;

    @NotNull(message = "Vui lòng chọn ngày đo")
    private LocalDate measuredAt;

    @NotNull(message = "Vui lòng nhập chiều cao")
    @DecimalMin(value = "50.0", message = "Chiều cao phải từ 50 cm")
    private BigDecimal heightCm;

    @NotNull(message = "Vui lòng nhập cân nặng")
    @DecimalMin(value = "2.0", message = "Cân nặng phải từ 2 kg")
    private BigDecimal weightKg;

    @NotNull(message = "Vui lòng nhập huyết áp tâm thu")
    @Min(value = 50, message = "Tâm thu quá thấp")
    @Max(value = 260, message = "Tâm thu quá cao")
    private Integer systolic;

    @NotNull(message = "Vui lòng nhập huyết áp tâm trương")
    @Min(value = 30, message = "Tâm trương quá thấp")
    @Max(value = 160, message = "Tâm trương quá cao")
    private Integer diastolic;

    @Min(value = 30, message = "Mạch quá thấp")
    @Max(value = 220, message = "Mạch quá cao")
    private Integer heartRate;

    private String notes;

    public boolean isHighBloodPressure() {
        return systolic != null && diastolic != null && (systolic >= 140 || diastolic >= 90);
    }

    public BigDecimal getBmi() {
        if (heightCm == null || weightKg == null || heightCm.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal heightM = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return weightKg.divide(heightM.multiply(heightM), 1, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public LocalDate getMeasuredAt() {
        return measuredAt;
    }

    public void setMeasuredAt(LocalDate measuredAt) {
        this.measuredAt = measuredAt;
    }

    public BigDecimal getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(BigDecimal heightCm) {
        this.heightCm = heightCm;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public Integer getSystolic() {
        return systolic;
    }

    public void setSystolic(Integer systolic) {
        this.systolic = systolic;
    }

    public Integer getDiastolic() {
        return diastolic;
    }

    public void setDiastolic(Integer diastolic) {
        this.diastolic = diastolic;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
