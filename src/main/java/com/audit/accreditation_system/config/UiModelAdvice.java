package com.audit.accreditation_system.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/*
 * Shared UI model attributes:
 * Makes role-aware Thymeleaf navigation available to every page.
 */
@ControllerAdvice
public class UiModelAdvice {

    @ModelAttribute("userRole")
    public String userRole(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "";
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .findFirst()
                .map(authority -> authority.replace("ROLE_", ""))
                .orElse("");
    }

    @ModelAttribute("logoutForm")
    public Object logoutForm() {
        return new Object();
    }
}
