package com.healnet.service;

import com.healnet.dto.DoctorProfileRequest;
import com.healnet.entity.DoctorProfile;
import com.healnet.entity.User;
import com.healnet.entity.VerificationStatus;
import com.healnet.repository.DoctorProfileRepository;
import com.healnet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private UserRepository userRepository;

    public DoctorProfile saveOrUpdateProfile(String email, DoctorProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new RuntimeException("Only users with role DOCTOR can create profiles");
        }

        Optional<DoctorProfile> profileOpt = doctorProfileRepository.findByUser(user);
        DoctorProfile profile;
        if (profileOpt.isPresent()) {
            profile = profileOpt.get();
        } else {
            profile = new DoctorProfile();
            profile.setUser(user);
        }

        profile.setQualification(request.getQualification());
        profile.setSpecialization(request.getSpecialization());
        profile.setExperience(request.getExperience());
        profile.setHospitalClinic(request.getHospitalClinic());
        profile.setMedicalLicenseNumber(request.getMedicalLicenseNumber());
        if (request.getProfilePhoto() != null) {
            profile.setProfilePhoto(request.getProfilePhoto());
        }
        if (request.getCertificate() != null) {
            profile.setCertificate(request.getCertificate());
        }
        profile.setConsultationFee(request.getConsultationFee());

        // Return to pending status upon registration/update until approved by an admin
        profile.setStatus(VerificationStatus.PENDING);

        return doctorProfileRepository.save(profile);
    }

    public DoctorProfile getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return doctorProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }

    public List<DoctorProfile> getPendingDoctors() {
        return doctorProfileRepository.findByStatus(VerificationStatus.PENDING);
    }

    public List<DoctorProfile> getApprovedDoctors() {
        return doctorProfileRepository.findByStatus(VerificationStatus.APPROVED);
    }

    public DoctorProfile verifyDoctor(Long doctorProfileId, String statusStr) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorProfileId)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        VerificationStatus status = VerificationStatus.valueOf(statusStr.toUpperCase());
        profile.setStatus(status);

        return doctorProfileRepository.save(profile);
    }
}
