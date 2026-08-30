package com.healnet.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@DynamicUpdate
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", referencedColumnName = "id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", referencedColumnName = "id", nullable = false)
    private User doctor;

    @Column(name = "appointment_time")
    private LocalDateTime appointmentTime;

    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "pay_status")
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(name = "payment_status")
    private String paymentStatus = "PENDING";

    @Column(name = "consultation_fee")
    private Double consultationFee;

    @Column(name = "meeting_room_name")
    private String meetingRoomName;
}
