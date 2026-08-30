package com.healnet.controller;

import com.healnet.dto.DoctorProfileRequest;
import com.healnet.dto.VerificationRequest;
import com.healnet.entity.DoctorProfile;
import com.healnet.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:4200")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @PostMapping("/profile")
    public ResponseEntity<?> saveOrUpdateProfile(Principal principal, @RequestBody DoctorProfileRequest request) {
        try {
            DoctorProfile profile = doctorService.saveOrUpdateProfile(principal.getName(), request);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/profile/me")
    public ResponseEntity<?> getMyProfile(Principal principal) {
        try {
            DoctorProfile profile = doctorService.getProfileByEmail(principal.getName());
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/approved")
    public ResponseEntity<List<DoctorProfile>> getApprovedDoctors() {
        return ResponseEntity.ok(doctorService.getApprovedDoctors());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorProfile>> getPendingDoctors() {
        return ResponseEntity.ok(doctorService.getPendingDoctors());
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> verifyDoctor(@PathVariable Long id, @RequestBody VerificationRequest request) {
        try {
            DoctorProfile profile = doctorService.verifyDoctor(id, request.getStatus());
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
