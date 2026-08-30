package com.healnet.controller;

import com.healnet.dto.AppointmentRequest;
import com.healnet.entity.Appointment;
import com.healnet.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<?> bookAppointment(Principal principal, @RequestBody AppointmentRequest request) {
        try {
            Appointment appointment = appointmentService.bookAppointment(principal.getName(), request);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/patient")
    public ResponseEntity<List<Appointment>> getPatientAppointments(Principal principal) {
        return ResponseEntity.ok(appointmentService.getPatientAppointments(principal.getName()));
    }

    @GetMapping("/doctor")
    public ResponseEntity<List<Appointment>> getDoctorAppointments(Principal principal) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(principal.getName()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusBody) {
        try {
            String status = statusBody.get("status");
            Appointment appointment = appointmentService.updateAppointmentStatus(id, status);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
