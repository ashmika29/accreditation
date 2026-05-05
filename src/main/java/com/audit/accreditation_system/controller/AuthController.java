package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.LoginForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Controller layer:
 * Serves authentication views. Login processing is handled by Spring Security.
 */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }
}
