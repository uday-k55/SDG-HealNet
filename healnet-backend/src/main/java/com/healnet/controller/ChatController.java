package com.healnet.controller;

import com.healnet.dto.ChatMessageRequest;
import com.healnet.entity.ChatMessage;
import com.healnet.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/{appointmentId}")
    public ResponseEntity<?> sendMessage(
            Principal principal,
            @PathVariable Long appointmentId,
            @RequestBody ChatMessageRequest request) {
        try {
            try {
                ChatMessage message = chatService.sendMessageByAppointment(principal.getName(), appointmentId, request.getContent());
                return ResponseEntity.ok(message);
            } catch (RuntimeException e) {
                if (e.getMessage() != null && e.getMessage().contains("Appointment not found")) {
                    ChatMessage message = chatService.sendMessage(principal.getName(), appointmentId, request.getContent());
                    return ResponseEntity.ok(message);
                }
                throw e;
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<?> getMessages(
            Principal principal,
            @PathVariable Long appointmentId) {
        try {
            try {
                List<ChatMessage> messages = chatService.getMessagesByAppointment(principal.getName(), appointmentId);
                return ResponseEntity.ok(messages);
            } catch (RuntimeException e) {
                if (e.getMessage() != null && e.getMessage().contains("Appointment not found")) {
                    List<ChatMessage> messages = chatService.getMessages(principal.getName(), appointmentId);
                    return ResponseEntity.ok(messages);
                }
                throw e;
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{appointmentId}/new")
    public ResponseEntity<?> getNewMessages(
            Principal principal,
            @PathVariable Long appointmentId,
            @RequestParam String after) {
        try {
            LocalDateTime afterTime;
            try {
                afterTime = LocalDateTime.parse(after);
            } catch (Exception parseEx) {
                afterTime = java.time.ZonedDateTime.parse(after).toLocalDateTime();
            }
            try {
                List<ChatMessage> messages = chatService.getNewMessagesByAppointment(principal.getName(), appointmentId, afterTime);
                return ResponseEntity.ok(messages);
            } catch (RuntimeException e) {
                if (e.getMessage() != null && e.getMessage().contains("Appointment not found")) {
                    List<ChatMessage> messages = chatService.getNewMessages(principal.getName(), appointmentId, afterTime);
                    return ResponseEntity.ok(messages);
                }
                throw e;
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
