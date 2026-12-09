package com.chickendelivery.config;

import com.chickendelivery.entity.Role;
import com.chickendelivery.entity.User;
import com.chickendelivery.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
public class AdminDataInitializer {

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.phone:}")
    private String adminPhone;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Check admin environment variables
            if (!StringUtils.hasText(adminName)
                    || !StringUtils.hasText(adminEmail)
                    || !StringUtils.hasText(adminPhone)
                    || !StringUtils.hasText(adminPassword)) {

                System.out.println(
                    "FreshNest admin initialization skipped. " +
                    "Admin environment variables are not configured."
                );

                return;
            }

            String email = adminEmail.trim().toLowerCase();
            String phone = adminPhone.trim();

            // Password security validation
            if (adminPassword.length() < 12) {

                throw new IllegalStateException(
                    "Admin password must contain at least 12 characters."
                );
            }

            // Check whether admin email already exists
            var existingUser =
                    userRepository.findByEmail(email);

            if (existingUser.isPresent()) {

                User existingAdmin = existingUser.get();

                if (existingAdmin.getRole() != Role.ADMIN) {

                    throw new IllegalStateException(
                        "Configured admin email belongs to a USER account."
                    );
                }

                System.out.println(
                    "======================================"
                );

                System.out.println(
                    "FRESHNEST ADMIN ALREADY EXISTS"
                );

                System.out.println(
                    "Admin initialization skipped."
                );

                System.out.println(
                    "======================================"
                );

                return;
            }

            // Check duplicate phone number
            if (userRepository.existsByPhone(phone)) {

                throw new IllegalStateException(
                    "Admin phone number already exists. " +
                    "Configure a different unique phone number."
                );
            }

            // Create initial administrator
            User admin = new User();

            admin.setName(adminName.trim());
            admin.setEmail(email);
            admin.setPhone(phone);

            // BCrypt password encryption
            admin.setPassword(
                passwordEncoder.encode(adminPassword)
            );

            admin.setAddress("FreshNest Administration");

            admin.setRole(Role.ADMIN);
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println(
                "======================================"
            );

            System.out.println(
                "FRESHNEST ADMIN ACCOUNT CREATED"
            );

            System.out.println(
                "Email : " + email
            );

            System.out.println(
                "Role  : ADMIN"
            );

            System.out.println(
                "Password stored securely using BCrypt."
            );

            System.out.println(
                "======================================"
            );
        };
    }
}