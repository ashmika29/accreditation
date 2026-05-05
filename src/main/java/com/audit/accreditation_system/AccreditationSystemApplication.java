package com.audit.accreditation_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * Root application package.
 *
 * Keep controllers, services, repositories, models, and configuration below this
 * package so Spring Boot can discover them through component scanning.
 */
@SpringBootApplication
public class AccreditationSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccreditationSystemApplication.class, args);
    }
}
