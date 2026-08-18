package com.healnet.controller;

import com.healnet.entity.DoctorProfile;
import com.healnet.entity.DoctorStatus;
import com.healnet.entity.User;
import com.healnet.entity.VerificationStatus;
import com.healnet.repository.AppointmentRepository;
import com.healnet.repository.DoctorProfileRepository;
import com.healnet.repository.PaymentRepository;
import com.healnet.repository.UserRepository;
import com.healnet.service.DoctorService;
import com.healnet.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalDoctors", doctorProfileRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("totalPayments", paymentRepository.count());
        stats.put("pendingApprovals", doctorProfileRepository.countByStatus(VerificationStatus.PENDING));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorProfile>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable Long id) {
        try {
            doctorService.deleteDoctorProfile(id);
            return ResponseEntity.ok(Map.of("message", "Doctor deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/doctors/{id}/blacklist")
    public ResponseEntity<?> blacklistDoctor(@PathVariable Long id) {
        try {
            DoctorProfile updated = doctorService.updateActiveStatus(id, DoctorStatus.BLACKLISTED);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/doctors/{id}/unblacklist")
    public ResponseEntity<?> unblacklistDoctor(@PathVariable Long id) {
        try {
            DoctorProfile updated = doctorService.updateActiveStatus(id, DoctorStatus.ACTIVE);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
