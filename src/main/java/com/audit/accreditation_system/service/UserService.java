package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Role;
import com.audit.accreditation_system.model.User;
import com.audit.accreditation_system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * Service layer:
 * Owns user-management use cases, including password encoding before persistence.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User createUser(String username, String rawPassword, Role role) {
        validateUser(username, rawPassword, role);

        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User(username.trim(), passwordEncoder.encode(rawPassword), role);
        return userRepository.save(user);
    }

    public List<Role> assignableRoles() {
        return List.of(Role.FACULTY, Role.AUDITOR);
    }

    private void validateUser(String username, String rawPassword, Role role) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (role == null || !assignableRoles().contains(role)) {
            throw new IllegalArgumentException("Only Faculty and Auditor roles can be assigned here.");
        }
    }
}
