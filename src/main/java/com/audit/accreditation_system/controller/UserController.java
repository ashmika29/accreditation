package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.UserForm;
import com.audit.accreditation_system.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * Controller layer:
 * Allows administrators to create and view application users.
 */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String userList(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "user-list";
    }

    @GetMapping("/admin/users/new")
    public String newUserForm(Model model) {
        addUserFormAttributes(model, new UserForm());
        return "user-form";
    }

    @PostMapping("/admin/users")
    public String createUser(
            @ModelAttribute UserForm userForm,
            RedirectAttributes redirectAttributes,
            Model model) {
        try {
            userService.createUser(userForm.getUsername(), userForm.getPassword(), userForm.getRole());
            redirectAttributes.addFlashAttribute("successMessage", "User created successfully.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            addUserFormAttributes(model, userForm);
            return "user-form";
        }
    }

    private void addUserFormAttributes(Model model, UserForm userForm) {
        model.addAttribute("userForm", userForm);
        model.addAttribute("roles", userService.assignableRoles());
    }
}
