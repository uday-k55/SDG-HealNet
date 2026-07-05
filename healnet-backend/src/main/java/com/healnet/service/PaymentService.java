package com.healnet.service;

import com.healnet.entity.Appointment;
import com.healnet.entity.AppointmentStatus;
import com.healnet.entity.Payment;
import com.healnet.repository.AppointmentRepository;
import com.healnet.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public Map<String, Object> createOrder(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new RuntimeException("Payment can only be made for confirmed appointments");
        }

        Double fee = appointment.getConsultationFee();
        if (fee == null || fee <= 0) {
            // Default fee if none is set
            fee = 500.0;
        }

        boolean isMock = razorpayKeyId == null || razorpayKeyId.contains("YOUR_KEY_ID") || razorpayKeySecret == null || razorpayKeySecret.contains("YOUR_KEY_SECRET");
        String orderId;
        int amountInPaise = (int) (fee * 100);

        if (isMock) {
            orderId = "order_mock_" + System.currentTimeMillis() + "_" + java.util.UUID.randomUUID().toString().substring(0, 8);
        } else {
            try {
                RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
                JSONObject orderRequest = new JSONObject();
                orderRequest.put("amount", amountInPaise);
                orderRequest.put("currency", "INR");
                orderRequest.put("receipt", "txn_" + appointmentId);

                Order order = razorpay.orders.create(orderRequest);
                orderId = order.get("id");
            } catch (Exception e) {
                throw new RuntimeException("Error creating Razorpay order: " + e.getMessage(), e);
            }
        }

        // Save transaction as PENDING in our payments table
        Optional<Payment> existingPaymentOpt = paymentRepository.findByAppointmentId(appointmentId);
        Payment payment = existingPaymentOpt.orElseGet(Payment::new);
        payment.setAppointment(appointment);
        payment.setRazorpayOrderId(orderId);
        payment.setAmount(fee);
        payment.setPaymentStatus("PENDING");
        payment.setPaymentDate(LocalDateTime.now());
        paymentRepository.save(payment);

        Map<String, Object> response = new HashMap<>();
        response.put("razorpayOrderId", orderId);
        response.put("amount", amountInPaise);
        response.put("currency", "INR");
        response.put("keyId", razorpayKeyId);

        return response;
    }

    @Transactional
    public void verifyPayment(Long appointmentId, String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found for order id: " + razorpayOrderId));

        boolean isMock = razorpayOrderId.startsWith("order_mock_");
        boolean isValid = isMock || verifySignature(razorpayOrderId, razorpayPaymentId, razorpaySignature, razorpayKeySecret);

        if (isValid) {
            payment.setRazorpayPaymentId(razorpayPaymentId);
            payment.setRazorpaySignature(razorpaySignature);
            payment.setPaymentStatus("SUCCESS");
            payment.setPaymentDate(LocalDateTime.now());
            paymentRepository.save(payment);

            Appointment appointment = payment.getAppointment();
            appointment.setStatus(AppointmentStatus.CONFIRMED);
            appointment.setPaymentStatus("PAID");
            appointmentRepository.save(appointment);
        } else {
            payment.setPaymentStatus("FAILED");
            payment.setPaymentDate(LocalDateTime.now());
            paymentRepository.save(payment);
            throw new RuntimeException("Invalid payment signature verification failed");
        }
    }

    private boolean verifySignature(String orderId, String paymentId, String signature, String secret) {
        try {
            String data = orderId + "|" + paymentId;
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] hash = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().equals(signature);
        } catch (Exception e) {
            return false;
        }
    }
}
