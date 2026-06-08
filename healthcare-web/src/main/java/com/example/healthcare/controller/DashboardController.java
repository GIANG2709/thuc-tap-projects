package com.example.healthcare.controller;

import com.example.healthcare.repository.AppointmentRepository;
import com.example.healthcare.repository.HealthMetricRepository;
import com.example.healthcare.repository.PatientRepository;
import com.example.healthcare.repository.PrescriptionRepository;
import com.example.healthcare.service.ReportService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final PatientRepository patientRepository;
    private final HealthMetricRepository healthMetricRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final ReportService reportService;

    public DashboardController(
            PatientRepository patientRepository,
            HealthMetricRepository healthMetricRepository,
            AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository,
            ReportService reportService) {
        this.patientRepository = patientRepository;
        this.healthMetricRepository = healthMetricRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("patientCount", patientRepository.count());
        model.addAttribute("metricCount", healthMetricRepository.count());
        model.addAttribute("appointmentCount", appointmentRepository.count());
        model.addAttribute("prescriptionCount", prescriptionRepository.count());
        model.addAttribute("upcomingAppointments", appointmentRepository.findTop5ByAppointmentTimeGreaterThanEqualOrderByAppointmentTimeAsc(LocalDateTime.now()));
        model.addAttribute("bpRatio", reportService.highBloodPressureRatioLast14Days());
        model.addAttribute("activePrescriptions", reportService.activePrescriptionsToday());
        return "dashboard";
    }
}
