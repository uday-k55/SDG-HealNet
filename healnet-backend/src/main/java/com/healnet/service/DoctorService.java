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

        if (profile.getActiveStatus() == com.healnet.entity.DoctorStatus.BLACKLISTED) {
            throw new RuntimeException("Account is blacklisted by administrator");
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
        DoctorProfile profile = doctorProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        if (profile.getActiveStatus() == com.healnet.entity.DoctorStatus.BLACKLISTED) {
            throw new RuntimeException("Account is blacklisted by administrator");
        }
        return profile;
    }

    public List<DoctorProfile> getPendingDoctors() {
        return doctorProfileRepository.findByStatus(VerificationStatus.PENDING);
    }

    public List<DoctorProfile> getApprovedDoctors() {
        return doctorProfileRepository.findByStatusAndActiveStatus(VerificationStatus.APPROVED, com.healnet.entity.DoctorStatus.ACTIVE);
    }

    public List<DoctorProfile> getAllDoctors() {
        List<DoctorProfile> profiles = doctorProfileRepository.findAll();
        List<User> doctorUsers = userRepository.findByRole(com.healnet.entity.Role.DOCTOR);
        for (User dUser : doctorUsers) {
            boolean exists = profiles.stream().anyMatch(p -> p.getUser() != null && p.getUser().getId().equals(dUser.getId()));
            if (!exists) {
                DoctorProfile emptyProfile = new DoctorProfile();
                emptyProfile.setUser(dUser);
                emptyProfile.setStatus(VerificationStatus.PENDING);
                emptyProfile.setActiveStatus(com.healnet.entity.DoctorStatus.ACTIVE);
                profiles.add(emptyProfile);
            }
        }
        return profiles;
    }

    public DoctorProfile verifyDoctor(Long doctorProfileId, String statusStr) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorProfileId)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));

        VerificationStatus status = VerificationStatus.valueOf(statusStr.toUpperCase());
        profile.setStatus(status);

        return doctorProfileRepository.save(profile);
    }

    public DoctorProfile updateActiveStatus(Long doctorProfileId, com.healnet.entity.DoctorStatus activeStatus) {
        Optional<DoctorProfile> profileOpt = doctorProfileRepository.findById(doctorProfileId);
        DoctorProfile profile;
        if (profileOpt.isPresent()) {
            profile = profileOpt.get();
        } else {
            // Find by userId if doctorProfileId was user id
            User user = userRepository.findById(doctorProfileId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found"));
            profile = doctorProfileRepository.findByUser(user)
                    .orElseGet(() -> {
                        DoctorProfile p = new DoctorProfile();
                        p.setUser(user);
                        return p;
                    });
        }
        profile.setActiveStatus(activeStatus);
        return doctorProfileRepository.save(profile);
    }

    public void deleteDoctorProfile(Long doctorProfileId) {
        Optional<DoctorProfile> profileOpt = doctorProfileRepository.findById(doctorProfileId);
        if (profileOpt.isPresent()) {
            DoctorProfile profile = profileOpt.get();
            User user = profile.getUser();
            doctorProfileRepository.delete(profile);
            if (user != null) {
                userRepository.delete(user);
            }
        } else {
            User user = userRepository.findById(doctorProfileId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found"));
            doctorProfileRepository.findByUser(user).ifPresent(p -> doctorProfileRepository.delete(p));
            userRepository.delete(user);
        }
    }
}
