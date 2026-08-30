package com.healnet.dto;

import lombok.Data;

@Data
public class PrescriptionRequest {
    private Long appointmentId;
    private String symptoms;
    private String diagnosis;
    private String medicines;
    private String instructions;
}
