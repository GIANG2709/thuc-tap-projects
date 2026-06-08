package com.example.healthcare.controller;

import com.example.healthcare.model.Prescription;
import com.example.healthcare.repository.PatientRepository;
import com.example.healthcare.repository.PrescriptionRepository;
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
    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;

    public PrescriptionController(PrescriptionRepository prescriptionRepository, PatientRepository patientRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", prescriptionRepository.findAll());
        return "prescriptions/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("prescription", new Prescription());
        model.addAttribute("patients", patientRepository.findAll());
        return "prescriptions/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Prescription prescription, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientRepository.findAll());
            return "prescriptions/form";
        }
        prescriptionRepository.save(prescription);
        return "redirect:/prescriptions";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", prescriptionRepository.findById(id).orElseThrow());
        model.addAttribute("patients", patientRepository.findAll());
        return "prescriptions/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        prescriptionRepository.deleteById(id);
        return "redirect:/prescriptions";
    }
}
