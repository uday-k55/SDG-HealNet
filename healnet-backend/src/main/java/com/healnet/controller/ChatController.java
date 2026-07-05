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

    @PostMapping("/{prescriptionId}")
    public ResponseEntity<?> sendMessage(
            Principal principal,
            @PathVariable Long prescriptionId,
            @RequestBody ChatMessageRequest request) {
        try {
            ChatMessage message = chatService.sendMessage(principal.getName(), prescriptionId, request.getContent());
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{prescriptionId}")
    public ResponseEntity<?> getMessages(
            Principal principal,
            @PathVariable Long prescriptionId) {
        try {
            List<ChatMessage> messages = chatService.getMessages(principal.getName(), prescriptionId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{prescriptionId}/new")
    public ResponseEntity<?> getNewMessages(
            Principal principal,
            @PathVariable Long prescriptionId,
            @RequestParam String after) {
        try {
            LocalDateTime afterTime = LocalDateTime.parse(after);
            List<ChatMessage> messages = chatService.getNewMessages(principal.getName(), prescriptionId, afterTime);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
