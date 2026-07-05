package com.healnet.dto;

import lombok.Data;

@Data
public class VerificationRequest {
    private String status; // APPROVED or REJECTED
}
