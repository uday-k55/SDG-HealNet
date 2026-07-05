package com.healnet.controller;

import com.healnet.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order/{appointmentId}")
    public ResponseEntity<?> createOrder(@PathVariable Long appointmentId) {
        try {
            Map<String, Object> orderData = paymentService.createOrder(appointmentId);
            return ResponseEntity.ok(orderData);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, Object> payload) {
        try {
            Long appointmentId = Long.valueOf(payload.get("appointmentId").toString());
            String razorpayOrderId = payload.get("razorpayOrderId").toString();
            String razorpayPaymentId = payload.get("razorpayPaymentId").toString();
            String razorpaySignature = payload.get("razorpaySignature").toString();

            paymentService.verifyPayment(appointmentId, razorpayOrderId, razorpayPaymentId, razorpaySignature);
            return ResponseEntity.ok(Map.of("message", "Payment verified successfully", "status", "PAID"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
