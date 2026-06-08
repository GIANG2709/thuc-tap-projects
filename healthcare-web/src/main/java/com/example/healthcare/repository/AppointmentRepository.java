package com.example.healthcare.repository;

import com.example.healthcare.model.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findTop5ByAppointmentTimeGreaterThanEqualOrderByAppointmentTimeAsc(LocalDateTime appointmentTime);
}
