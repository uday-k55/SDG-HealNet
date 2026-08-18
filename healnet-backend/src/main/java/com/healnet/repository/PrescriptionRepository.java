package com.healnet.repository;

import com.healnet.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientEmailOrderByCreatedDateDesc(String patientEmail);
    List<Prescription> findByDoctorEmailOrderByCreatedDateDesc(String doctorEmail);
    java.util.Optional<Prescription> findByAppointmentId(Long appointmentId);
}
