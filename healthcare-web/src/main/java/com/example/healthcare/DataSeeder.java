package com.example.healthcare;

import com.example.healthcare.model.Appointment;
import com.example.healthcare.model.AppointmentStatus;
import com.example.healthcare.model.Gender;
import com.example.healthcare.model.HealthMetric;
import com.example.healthcare.model.Patient;
import com.example.healthcare.model.Prescription;
import com.example.healthcare.repository.AppointmentRepository;
import com.example.healthcare.repository.HealthMetricRepository;
import com.example.healthcare.repository.PatientRepository;
import com.example.healthcare.repository.PrescriptionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PatientRepository patientRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public DataSeeder(
            PatientRepository patientRepository,
            HealthMetricRepository healthMetricRepository,
            AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository) {
        this.patientRepository = patientRepository;
        this.healthMetricRepository = healthMetricRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Override
    public void run(String... args) {
        if (patientRepository.count() > 0) {
            return;
        }

        Patient lan = patient("Nguyễn Lan Anh", LocalDate.of(1988, 3, 12), Gender.FEMALE, "0901234567", "lan.anh@example.com", "Quận 3, TP.HCM");
        Patient minh = patient("Trần Minh Khoa", LocalDate.of(1976, 9, 4), Gender.MALE, "0912345678", "minh.khoa@example.com", "Hải Châu, Đà Nẵng");
        Patient thao = patient("Phạm Thu Thảo", LocalDate.of(1992, 6, 22), Gender.FEMALE, "0987654321", "thu.thao@example.com", "Cầu Giấy, Hà Nội");
        Patient hung = patient("Lê Quốc Hưng", LocalDate.of(1968, 11, 30), Gender.MALE, "0933557799", "quoc.hung@example.com", "Ninh Kiều, Cần Thơ");
        patientRepository.save(lan);
        patientRepository.save(minh);
        patientRepository.save(thao);
        patientRepository.save(hung);

        metric(lan, -10, "162", "62", 118, 76, 72, "Ổn định");
        metric(lan, -1, "162", "64", 126, 82, 75, "Tăng cân nhẹ");
        metric(minh, -12, "170", "88", 146, 94, 82, "Cần theo dõi huyết áp");
        metric(minh, -2, "170", "91", 152, 96, 86, "Huyết áp cao");
        metric(thao, -8, "158", "53", 112, 70, 68, "Bình thường");
        metric(thao, -3, "158", "54", 116, 72, 70, "Bình thường");
        metric(hung, -13, "166", "82", 138, 88, 78, "Cận ngưỡng");
        metric(hung, 0, "166", "86", 160, 98, 88, "Cần tái khám sớm");

        appointment(lan, 1, "BS. Nguyễn Hoàng", "Tái khám tổng quát", AppointmentStatus.SCHEDULED);
        appointment(minh, 3, "Phòng tim mạch", "Đánh giá huyết áp", AppointmentStatus.SCHEDULED);
        appointment(thao, 6, "BS. Lê Mai", "Tư vấn dinh dưỡng", AppointmentStatus.SCHEDULED);
        appointment(hung, 9, "Phòng nội tổng hợp", "Theo dõi thuốc", AppointmentStatus.SCHEDULED);

        prescription(lan, "Vitamin D3", "1000 IU", "1 viên/ngày", -5, 25, "Uống sau ăn sáng");
        prescription(minh, "Amlodipine", "5 mg", "1 viên/ngày", -30, 60, "Uống cùng khung giờ mỗi ngày");
        prescription(hung, "Metformin", "500 mg", "2 lần/ngày", -14, 45, "Uống sau bữa ăn");
        prescription(thao, "Sắt hữu cơ", "1 viên", "1 viên/ngày", -20, -1, "Đã kết thúc hôm qua");
    }

    private Patient patient(String name, LocalDate dob, Gender gender, String phone, String email, String address) {
        Patient patient = new Patient();
        patient.setFullName(name);
        patient.setDateOfBirth(dob);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        return patient;
    }

    private void metric(Patient patient, int days, String height, String weight, int systolic, int diastolic, int heartRate, String notes) {
        HealthMetric metric = new HealthMetric();
        metric.setPatient(patient);
        metric.setMeasuredAt(LocalDate.now().plusDays(days));
        metric.setHeightCm(new BigDecimal(height));
        metric.setWeightKg(new BigDecimal(weight));
        metric.setSystolic(systolic);
        metric.setDiastolic(diastolic);
        metric.setHeartRate(heartRate);
        metric.setNotes(notes);
        healthMetricRepository.save(metric);
    }

    private void appointment(Patient patient, int days, String provider, String reason, AppointmentStatus status) {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setAppointmentTime(LocalDateTime.now().plusDays(days).withHour(9 + days).withMinute(0).withSecond(0).withNano(0));
        appointment.setProvider(provider);
        appointment.setReason(reason);
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
    }

    private void prescription(Patient patient, String medication, String dosage, String frequency, int startOffset, int endOffset, String instructions) {
        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setMedicationName(medication);
        prescription.setDosage(dosage);
        prescription.setFrequency(frequency);
        prescription.setStartDate(LocalDate.now().plusDays(startOffset));
        prescription.setEndDate(LocalDate.now().plusDays(endOffset));
        prescription.setInstructions(instructions);
        prescriptionRepository.save(prescription);
    }
}
