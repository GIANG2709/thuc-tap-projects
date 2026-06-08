package com.healthcare.service;

import com.healthcare.entity.Appointment;
import com.healthcare.repository.AppointmentRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> upcoming(int limit) {
        return appointmentRepository.findTop5ByAppointmentTimeGreaterThanEqualOrderByAppointmentTimeAsc(LocalDateTime.now());
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id).orElseThrow();
    }

    public Appointment save(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public void deleteById(Long id) {
        appointmentRepository.deleteById(id);
    }

    public long count() {
        return appointmentRepository.count();
    }
}
