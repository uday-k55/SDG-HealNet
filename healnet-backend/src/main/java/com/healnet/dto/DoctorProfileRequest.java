package com.healnet.dto;

import lombok.Data;

@Data
public class DoctorProfileRequest {
    private String qualification;
    private String specialization;
    private Integer experience;
    private String hospitalClinic;
    private String medicalLicenseNumber;
    private String profilePhoto;
    private String certificate;
    private Double consultationFee;
}
