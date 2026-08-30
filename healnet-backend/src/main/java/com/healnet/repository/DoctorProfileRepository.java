package com.healnet.repository;

import com.healnet.entity.DoctorProfile;
import com.healnet.entity.User;
import com.healnet.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
    Optional<DoctorProfile> findByUser(User user);
    Optional<DoctorProfile> findByUserId(Long userId);
    List<DoctorProfile> findByStatus(VerificationStatus status);
    List<DoctorProfile> findByStatusAndActiveStatus(VerificationStatus status, com.healnet.entity.DoctorStatus activeStatus);
    long countByStatus(VerificationStatus status);
}
