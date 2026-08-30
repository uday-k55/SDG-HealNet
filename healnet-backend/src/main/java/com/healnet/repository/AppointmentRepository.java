package com.healnet.repository;

import com.healnet.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByPatientEmailOrderByAppointmentTimeDesc(String patientEmail);
    List<Appointment> findByDoctorEmailOrderByAppointmentTimeDesc(String doctorEmail);
}
