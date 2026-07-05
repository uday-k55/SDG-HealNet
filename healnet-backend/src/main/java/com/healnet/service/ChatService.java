package com.healnet.service;

import com.healnet.entity.ChatMessage;
import com.healnet.entity.Prescription;
import com.healnet.entity.User;
import com.healnet.repository.ChatMessageRepository;
import com.healnet.repository.PrescriptionRepository;
import com.healnet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Validates that the logged-in user is either the patient or doctor on this prescription.
     */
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
