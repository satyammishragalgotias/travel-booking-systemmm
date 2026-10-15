package com.wanderly.service;

import com.wanderly.dto.AuthResponse;
import com.wanderly.dto.LoginRequest;
import com.wanderly.dto.RegisterRequest;
import com.wanderly.exception.BadRequestException;
import com.wanderly.model.User;
import com.wanderly.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new BadRequestException("An account with this email address already exists.");
        }

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setFullName(req.getFullName().trim());
        u.setPhone(req.getPhone() != null ? req.getPhone().trim() : null);
        u.setRole("USER");

        User saved = userRepository.insert(u);
        String token = UUID.randomUUID().toString();
        return new AuthResponse(saved.getId(), saved.getEmail(), saved.getFullName(), saved.getRole(), token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid email or password."));

        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password.");
        }

        String token = UUID.randomUUID().toString();
        return new AuthResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRole(), token);
    }
}
