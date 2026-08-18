package com.healnet.repository;

import com.healnet.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByPrescriptionIdOrderBySentAtAsc(Long prescriptionId);
    List<ChatMessage> findByPrescriptionIdAndSentAtAfterOrderBySentAtAsc(Long prescriptionId, LocalDateTime after);
    List<ChatMessage> findByAppointmentIdOrderBySentAtAsc(Long appointmentId);
    List<ChatMessage> findByAppointmentIdAndSentAtAfterOrderBySentAtAsc(Long appointmentId, LocalDateTime after);
}
