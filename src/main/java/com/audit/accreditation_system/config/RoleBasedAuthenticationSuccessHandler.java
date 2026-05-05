package com.audit.accreditation_system.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/*
 * Redirects authenticated users to the correct landing page for their role.
 */
@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        String redirectUrl = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .findFirst()
                .map(this::resolveRedirectUrl)
                .orElse("/login?error");

        response.sendRedirect(redirectUrl);
    }

    private String resolveRedirectUrl(String authority) {
        return switch (authority) {
            case "ROLE_ADMIN" -> "/admin/dashboard";
            case "ROLE_FACULTY" -> "/faculty/home";
            case "ROLE_AUDITOR" -> "/audit/view";
            default -> "/login?error";
        };
    }
}
