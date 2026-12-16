package com.cybershield.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybershield.dto.RegisterRequestDto;
import com.cybershield.entity.User;
import com.cybershield.enums.Role;
import com.cybershield.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegisterRequestDto dto) {

        if (userRepository.existsByEmail(
                dto.getEmail().trim().toLowerCase())) {

            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {

            throw new IllegalArgumentException(
                    "Password and confirm password do not match");
        }

        // Validate selected role
        Role selectedRole;

        try {
            selectedRole = Role.valueOf(
                    dto.getRole().trim().toUpperCase());

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Please select a valid account role");
        }

        // Create user
        User user = new User();

        user.setName(dto.getName().trim());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setPhone(dto.getPhone());

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(dto.getPassword()));

        user.setRole(selectedRole);

        userRepository.save(user);
    }

    // Keep this method if any existing code still uses it
    @Transactional
    public void registerCitizen(RegisterRequestDto dto) {
        dto.setRole("CITIZEN");
        register(dto);
    }
}