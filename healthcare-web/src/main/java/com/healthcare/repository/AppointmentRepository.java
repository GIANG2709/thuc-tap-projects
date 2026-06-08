package com.healthcare.repository;

import com.healthcare.entity.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findTop5ByAppointmentTimeGreaterThanEqualOrderByAppointmentTimeAsc(LocalDateTime appointmentTime);
}

