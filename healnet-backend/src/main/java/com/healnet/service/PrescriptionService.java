package com.healnet.service;

import com.healnet.dto.PrescriptionRequest;
import com.healnet.entity.Appointment;
import com.healnet.entity.AppointmentStatus;
import com.healnet.entity.Prescription;
import com.healnet.entity.User;
import com.healnet.repository.AppointmentRepository;
import com.healnet.repository.PrescriptionRepository;
import com.healnet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    public Prescription createPrescription(String doctorEmail, PrescriptionRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (!appointment.getDoctor().getEmail().equals(doctorEmail)) {
            throw new RuntimeException("Unauthorized: You are not the doctor for this appointment");
        }

        // Auto mark appointment as COMPLETED
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setPatient(appointment.getPatient());
        prescription.setDoctor(appointment.getDoctor());
        prescription.setSymptoms(request.getSymptoms());
        prescription.setDiagnosis(request.getDiagnosis());
        prescription.setMedicines(request.getMedicines());
        prescription.setInstructions(request.getInstructions());
        prescription.setCreatedDate(LocalDateTime.now());

        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getPatientPrescriptions(String patientEmail) {
        return prescriptionRepository.findByPatientEmailOrderByCreatedDateDesc(patientEmail);
    }

    public List<Prescription> getDoctorPrescriptions(String doctorEmail) {
        return prescriptionRepository.findByDoctorEmailOrderByCreatedDateDesc(doctorEmail);
    }
}
