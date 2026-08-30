package com.healnet.service;

import com.healnet.dto.AppointmentRequest;
import com.healnet.entity.Appointment;
import com.healnet.entity.AppointmentStatus;
import com.healnet.entity.DoctorProfile;
import com.healnet.entity.User;
import com.healnet.entity.VerificationStatus;
import com.healnet.repository.AppointmentRepository;
import com.healnet.repository.DoctorProfileRepository;
import com.healnet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    public Appointment bookAppointment(String patientEmail, AppointmentRequest request) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Verify that the doctor is approved
        DoctorProfile doctorProfile = doctorProfileRepository.findByUser(doctor)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        if (doctorProfile.getStatus() != VerificationStatus.APPROVED || doctorProfile.getActiveStatus() == com.healnet.entity.DoctorStatus.BLACKLISTED) {
            throw new RuntimeException("This doctor is not available to take consultations");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setConsultationFee(doctorProfile.getConsultationFee());

        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getPatientAppointments(String patientEmail) {
        return appointmentRepository.findByPatientEmailOrderByAppointmentTimeDesc(patientEmail);
    }

    public List<Appointment> getDoctorAppointments(String doctorEmail) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        DoctorProfile doctorProfile = doctorProfileRepository.findByUser(doctor).orElse(null);
        if (doctorProfile != null && doctorProfile.getActiveStatus() == com.healnet.entity.DoctorStatus.BLACKLISTED) {
            throw new RuntimeException("Account blacklisted by administrator");
        }
        return appointmentRepository.findByDoctorEmailOrderByAppointmentTimeDesc(doctorEmail);
    }

    public Appointment updateAppointmentStatus(Long id, String statusStr) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        AppointmentStatus status = AppointmentStatus.valueOf(statusStr.toUpperCase());
        appointment.setStatus(status);

        if (status == AppointmentStatus.CONFIRMED) {
            appointment.setPaymentStatus("PENDING");
            if (appointment.getMeetingRoomName() == null) {
                // Generate Jitsi Meet unique room name
                String cleanPatientName = appointment.getPatient().getFirstName().replaceAll("[^a-zA-Z0-9]", "");
                String cleanDoctorName = appointment.getDoctor().getFirstName().replaceAll("[^a-zA-Z0-9]", "");
                String roomName = "HealNet-" + cleanPatientName + "-" + cleanDoctorName + "-" + UUID.randomUUID().toString().substring(0, 8);
                appointment.setMeetingRoomName(roomName);
            }
        } else if (status == AppointmentStatus.REJECTED) {
            appointment.setPaymentStatus("NOT_REQUIRED");
        }

        return appointmentRepository.save(appointment);
    }
}
