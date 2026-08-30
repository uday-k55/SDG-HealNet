package com.healnet.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "doctor_profiles")
@Data
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    private String qualification;
    private String specialization;
    private Integer experience;

    @Column(name = "hospital_clinic")
    private String hospitalClinic;

    @Column(name = "medical_license_number")
    private String medicalLicenseNumber;

    @Column(name = "profile_photo", length = 1000)
    private String profilePhoto;

    @Column(length = 1000)
    private String certificate;

    @Column(name = "consultation_fee")
    private Double consultationFee;

    @Enumerated(EnumType.STRING)
    private VerificationStatus status = VerificationStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "active_status")
    private DoctorStatus activeStatus = DoctorStatus.ACTIVE;
}
