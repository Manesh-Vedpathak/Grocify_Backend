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

            // Check required admin environment variables
            if (!StringUtils.hasText(adminName)
                    || !StringUtils.hasText(adminEmail)
                    || !StringUtils.hasText(adminPhone)
                    || !StringUtils.hasText(adminPassword)) {

                System.out.println(
                    "FreshNest admin initialization skipped. " +
                    "Required admin environment variables are missing."
                );

                return;
            }

            String name = adminName.trim();
            String email = adminEmail.trim().toLowerCase();
            String phone = adminPhone.trim();

            // Validate admin password
            if (adminPassword.length() < 12) {
                throw new IllegalStateException(
                    "Admin password must contain at least 12 characters."
                );
            }

            // Check whether the email already exists
            var existingUser = userRepository.findByEmail(email);

            if (existingUser.isPresent()) {

                User existingAdmin = existingUser.get();

                if (existingAdmin.getRole() != Role.ADMIN) {
                    throw new IllegalStateException(
                        "Configured admin email belongs to a USER account. " +
                        "Use a different admin email."
                    );
                }

                System.out.println(
                    "FreshNest admin already exists. Initialization skipped."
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

            // Create administrator account
            User admin = new User();

            admin.setName(name);
            admin.setEmail(email);
            admin.setPhone(phone);

            // Store BCrypt-encoded password
            admin.setPassword(
                passwordEncoder.encode(adminPassword)
            );

            admin.setAddress("FreshNest Administration");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println(
                "FreshNest admin account created successfully."
            );

            System.out.println("Admin email: " + email);
            System.out.println("Admin role: ADMIN");
        };
    }
}