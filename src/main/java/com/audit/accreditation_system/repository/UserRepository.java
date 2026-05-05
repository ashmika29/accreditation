package com.audit.accreditation_system.repository;

import com.audit.accreditation_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
 * Repository layer:
 * Handles persistence access for User records.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
