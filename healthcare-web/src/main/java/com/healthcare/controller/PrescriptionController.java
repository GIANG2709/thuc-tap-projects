package com.healthcare.controller;

import com.healthcare.entity.Prescription;
import com.healthcare.service.PatientService;
import com.healthcare.service.PrescriptionService;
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
@RequestMapping("/prescriptions")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;
    private final PatientService patientService;

    public PrescriptionController(PrescriptionService prescriptionService, PatientService patientService) {
        this.prescriptionService = prescriptionService;
        this.patientService = patientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", prescriptionService.findAll());
        return "prescriptions/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("prescription", new Prescription());
        model.addAttribute("patients", patientService.findAll());
        return "prescriptions/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Prescription prescription, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientService.findAll());
            return "prescriptions/form";
        }
        prescriptionService.save(prescription);
        return "redirect:/prescriptions";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", prescriptionService.findById(id));
        model.addAttribute("patients", patientService.findAll());
        return "prescriptions/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        prescriptionService.deleteById(id);
        return "redirect:/prescriptions";
    }
}

