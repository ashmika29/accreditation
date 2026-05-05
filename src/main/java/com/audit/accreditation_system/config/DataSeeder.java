package com.audit.accreditation_system.config;

import com.audit.accreditation_system.model.Role;
import com.audit.accreditation_system.model.User;
import com.audit.accreditation_system.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * Startup data seeding:
 * Creates default users once so the role-based pages can be tested immediately.
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedDefaultUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            createUserIfMissing(userRepository, passwordEncoder, "admin", "admin123", Role.ADMIN);
            createUserIfMissing(userRepository, passwordEncoder, "faculty", "faculty123", Role.FACULTY);
            createUserIfMissing(userRepository, passwordEncoder, "auditor", "auditor123", Role.AUDITOR);
        };
    }

    private void createUserIfMissing(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String username,
            String rawPassword,
            Role role) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }

        User user = new User(username, passwordEncoder.encode(rawPassword), role);
        userRepository.save(user);
    }
}
