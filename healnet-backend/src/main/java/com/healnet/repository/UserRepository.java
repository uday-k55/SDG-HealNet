package com.healnet.repository;

import com.healnet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    java.util.List<User> findByRole(com.healnet.entity.Role role);
}