package com.healnet.controller;

import com.healnet.dto.PrescriptionRequest;
import com.healnet.entity.Prescription;
import com.healnet.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@CrossOrigin(origins = "http://localhost:4200")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    public ResponseEntity<?> createPrescription(Principal principal, @RequestBody PrescriptionRequest request) {
        try {
            Prescription prescription = prescriptionService.createPrescription(principal.getName(), request);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/patient")
    public ResponseEntity<List<Prescription>> getPatientPrescriptions(Principal principal) {
        return ResponseEntity.ok(prescriptionService.getPatientPrescriptions(principal.getName()));
    }

    @GetMapping("/doctor")
    public ResponseEntity<List<Prescription>> getDoctorPrescriptions(Principal principal) {
        return ResponseEntity.ok(prescriptionService.getDoctorPrescriptions(principal.getName()));
    }
}
