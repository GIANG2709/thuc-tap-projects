package com.healthcare.controller;

import com.healthcare.entity.HealthMetric;
import com.healthcare.service.HealthMetricService;
import com.healthcare.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/metrics")
public class HealthMetricController {
    private final HealthMetricService healthMetricService;
    private final PatientService patientService;

    public HealthMetricController(HealthMetricService healthMetricService, PatientService patientService) {
        this.healthMetricService = healthMetricService;
        this.patientService = patientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("metrics", healthMetricService.findAll());
        return "metrics/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("metric", new HealthMetric());
        model.addAttribute("patients", patientService.findAll());
        return "metrics/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("metric") HealthMetric metric, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientService.findAll());
            return "metrics/form";
        }
        healthMetricService.save(metric);
        return "redirect:/metrics";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("metric", healthMetricService.findById(id));
        model.addAttribute("patients", patientService.findAll());
        return "metrics/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        healthMetricService.deleteById(id);
        return "redirect:/metrics";
    }
}

