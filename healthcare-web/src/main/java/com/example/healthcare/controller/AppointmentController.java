package com.example.healthcare.controller;

import com.example.healthcare.model.Appointment;
import com.example.healthcare.model.AppointmentStatus;
import com.example.healthcare.repository.AppointmentRepository;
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
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public AppointmentController(AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    @ModelAttribute("statuses")
    public AppointmentStatus[] statuses() {
        return AppointmentStatus.values();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "appointments/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("patients", patientRepository.findAll());
        return "appointments/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Appointment appointment, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientRepository.findAll());
            return "appointments/form";
        }
        appointmentRepository.save(appointment);
        return "redirect:/appointments";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("appointment", appointmentRepository.findById(id).orElseThrow());
        model.addAttribute("patients", patientRepository.findAll());
        return "appointments/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/appointments";
    }
}
