package com.healnet.service;

import com.healnet.entity.User;
import com.healnet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // 1. Import this
import org.springframework.stereotype.Service;
import java.util.Optional;
import com.healnet.dto.LoginRequest;
import com.healnet.dto.LoginResponse;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // 2. Inject it here

    @Autowired
    private JwtService jwtService;

    public User registerUser(User user) {
        if(userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // 3. Encrypt the password before saving it to the database!
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if(userOptional.isEmpty()) {
            throw new RuntimeException("Invalid Email or Password");
        }

        User user = userOptional.get();

        // This will now work without the red underline
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if(!passwordMatches) {
            throw new RuntimeException("Invalid Email or Password");
        }

        String token = jwtService.generateToken(user.getEmail());
        return new LoginResponse(
            token,
            user.getRole().name(),
            user.getFirstName()
        );
    }

    @Autowired
    private com.healnet.repository.DoctorProfileRepository doctorProfileRepository;

    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        doctorProfileRepository.findByUser(user).ifPresent(p -> doctorProfileRepository.delete(p));
        userRepository.delete(user);
    }
}