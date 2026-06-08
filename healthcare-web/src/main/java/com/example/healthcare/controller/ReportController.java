package com.example.healthcare.controller;

import com.example.healthcare.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String reports(Model model) {
        model.addAttribute("topBmiPatients", reportService.topPatientsByLatestBmi(5));
        model.addAttribute("bpRatio", reportService.highBloodPressureRatioLast14Days());
        model.addAttribute("activePrescriptions", reportService.activePrescriptionsToday());
        return "reports/index";
    }
}
