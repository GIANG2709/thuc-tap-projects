package com.healthcare.controller;

import com.healthcare.service.AppointmentService;
import com.healthcare.service.HealthMetricService;
import com.healthcare.service.PatientService;
import com.healthcare.service.PrescriptionService;
import com.healthcare.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final PatientService patientService;
    private final HealthMetricService healthMetricService;
    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;
    private final ReportService reportService;

    public DashboardController(
            PatientService patientService,
            HealthMetricService healthMetricService,
            AppointmentService appointmentService,
            PrescriptionService prescriptionService,
            ReportService reportService) {
        this.patientService = patientService;
        this.healthMetricService = healthMetricService;
        this.appointmentService = appointmentService;
        this.prescriptionService = prescriptionService;
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("patientCount", patientService.count());
        model.addAttribute("metricCount", healthMetricService.count());
        model.addAttribute("appointmentCount", appointmentService.count());
        model.addAttribute("prescriptionCount", prescriptionService.count());
        model.addAttribute("upcomingAppointments", appointmentService.upcoming(5));
        model.addAttribute("bpRatio", reportService.highBloodPressureRatioLast14Days());
        model.addAttribute("activePrescriptions", reportService.activePrescriptionsToday());
        return "dashboard";
    }
}

