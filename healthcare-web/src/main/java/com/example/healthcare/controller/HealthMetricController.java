package com.example.healthcare.controller;

import com.example.healthcare.model.HealthMetric;
import com.example.healthcare.repository.HealthMetricRepository;
import com.example.healthcare.repository.PatientRepository;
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
    private final HealthMetricRepository healthMetricRepository;
    private final PatientRepository patientRepository;

    public HealthMetricController(HealthMetricRepository healthMetricRepository, PatientRepository patientRepository) {
        this.healthMetricRepository = healthMetricRepository;
        this.patientRepository = patientRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("metrics", healthMetricRepository.findAll());
        return "metrics/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("metric", new HealthMetric());
        model.addAttribute("patients", patientRepository.findAll());
        return "metrics/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("metric") HealthMetric metric, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientRepository.findAll());
            return "metrics/form";
        }
        healthMetricRepository.save(metric);
        return "redirect:/metrics";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("metric", healthMetricRepository.findById(id).orElseThrow());
        model.addAttribute("patients", patientRepository.findAll());
        return "metrics/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        healthMetricRepository.deleteById(id);
        return "redirect:/metrics";
    }
}
