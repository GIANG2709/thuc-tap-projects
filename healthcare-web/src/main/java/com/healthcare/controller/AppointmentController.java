package com.healthcare.controller;

import com.healthcare.entity.Appointment;
import com.healthcare.entity.AppointmentStatus;
import com.healthcare.service.AppointmentService;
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
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;
    private final PatientService patientService;

    public AppointmentController(AppointmentService appointmentService, PatientService patientService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
    }

    @ModelAttribute("statuses")
    public AppointmentStatus[] statuses() {
        return AppointmentStatus.values();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        return "appointments/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("patients", patientService.findAll());
        return "appointments/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Appointment appointment, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patients", patientService.findAll());
            return "appointments/form";
        }
        appointmentService.save(appointment);
        return "redirect:/appointments";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("appointment", appointmentService.findById(id));
        model.addAttribute("patients", patientService.findAll());
        return "appointments/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        appointmentService.deleteById(id);
        return "redirect:/appointments";
    }
}

