package com.chickendelivery.service;

import com.chickendelivery.dto.RegisterRequest;
import com.chickendelivery.entity.Role;
import com.chickendelivery.entity.User;
import com.chickendelivery.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerUser(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        String phone = request.getPhone().trim();

        // Check email
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Check phone
        if (userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException(
                    "Phone number is already registered"
            );
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPhone(phone);

        // BCrypt password encryption
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setAddress(request.getAddress());

        // Public registration ALWAYS creates USER
        user.setRole(Role.USER);

        user.setActive(true);

        userRepository.save(user);
    }
}