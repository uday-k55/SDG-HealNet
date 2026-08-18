package com.healnet.service;

import com.healnet.entity.Appointment;
import com.healnet.entity.AppointmentStatus;
import com.healnet.entity.ChatMessage;
import com.healnet.entity.Prescription;
import com.healnet.entity.User;
import com.healnet.repository.AppointmentRepository;
import com.healnet.repository.ChatMessageRepository;
import com.healnet.repository.PrescriptionRepository;
import com.healnet.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void initSchema() {
        try {
            jdbcTemplate.execute("ALTER TABLE chat_messages MODIFY COLUMN prescription_id BIGINT NULL");
        } catch (Exception e) {
            // Ignore if column modification is not required or table doesn't exist yet
        }
    }

    private void validateAppointmentAccess(User user, Appointment appointment) {
        boolean isPatient = appointment.getPatient().getId().equals(user.getId());
        boolean isDoctor = appointment.getDoctor().getId().equals(user.getId());
        if (!isPatient && !isDoctor) {
            throw new RuntimeException("You do not have access to this chat");
        }

        String payStatus = appointment.getPaymentStatus();
        boolean isPaid = payStatus != null && (payStatus.equalsIgnoreCase("PAID") || payStatus.equalsIgnoreCase("SUCCESS"));
        boolean isConfirmedOrCompleted = appointment.getStatus() == AppointmentStatus.CONFIRMED || appointment.getStatus() == AppointmentStatus.COMPLETED;
        
        if (!isPaid && !isConfirmedOrCompleted) {
            throw new RuntimeException("Chat is only available after successful payment");
        }
    }

    public ChatMessage sendMessageByAppointment(String email, Long appointmentId, String content) {
        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        validateAppointmentAccess(sender, appointment);

        ChatMessage message = new ChatMessage();
        message.setAppointment(appointment);
        
        // Link prescription if present for this appointment
        prescriptionRepository.findByAppointmentId(appointmentId).ifPresent(message::setPrescription);

        message.setSender(sender);
        message.setContent(content);
        message.setSenderRole(sender.getRole().name());
        message.setSentAt(LocalDateTime.now());

        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getMessagesByAppointment(String email, Long appointmentId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        validateAppointmentAccess(user, appointment);

        List<ChatMessage> messages = chatMessageRepository.findByAppointmentIdOrderBySentAtAsc(appointmentId);
        if (messages.isEmpty()) {
            Optional<Prescription> pOpt = prescriptionRepository.findByAppointmentId(appointmentId);
            if (pOpt.isPresent()) {
                messages = chatMessageRepository.findByPrescriptionIdOrderBySentAtAsc(pOpt.get().getId());
            }
        }
        return messages;
    }

    public List<ChatMessage> getNewMessagesByAppointment(String email, Long appointmentId, LocalDateTime after) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        validateAppointmentAccess(user, appointment);

        return chatMessageRepository.findByAppointmentIdAndSentAtAfterOrderBySentAtAsc(appointmentId, after);
    }

    private void validateAccess(User user, Prescription prescription) {
        boolean isPatient = prescription.getPatient().getId().equals(user.getId());
        boolean isDoctor = prescription.getDoctor().getId().equals(user.getId());
        if (!isPatient && !isDoctor) {
            throw new RuntimeException("You do not have access to this chat");
        }
    }

    public ChatMessage sendMessage(String email, Long prescriptionId, String content) {
        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        validateAccess(sender, prescription);

        ChatMessage message = new ChatMessage();
        message.setPrescription(prescription);
        if (prescription.getAppointment() != null) {
            message.setAppointment(prescription.getAppointment());
        }
        message.setSender(sender);
        message.setContent(content);
        message.setSenderRole(sender.getRole().name());
        message.setSentAt(LocalDateTime.now());

        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getMessages(String email, Long prescriptionId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        validateAccess(user, prescription);

        return chatMessageRepository.findByPrescriptionIdOrderBySentAtAsc(prescriptionId);
    }

    public List<ChatMessage> getNewMessages(String email, Long prescriptionId, LocalDateTime after) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        validateAccess(user, prescription);

        return chatMessageRepository.findByPrescriptionIdAndSentAtAfterOrderBySentAtAsc(prescriptionId, after);
    }
}
