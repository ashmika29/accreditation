package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.DashboardStats;
import com.audit.accreditation_system.model.ReviewDecisionForm;
import com.audit.accreditation_system.service.DashboardService;
import com.audit.accreditation_system.service.SubmissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

/*
 * Controller layer:
 * Provides protected role-specific pages after successful login.
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final SubmissionService submissionService;

    public DashboardController(DashboardService dashboardService, SubmissionService submissionService) {
        this.dashboardService = dashboardService;
        this.submissionService = submissionService;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        DashboardStats stats = dashboardService.buildAdminDashboard();
        addDashboardAttributes(model, stats, true);
        return "dashboard";
    }

    @GetMapping("/faculty/home")
    public String facultyHome(Model model, Principal principal) {
        DashboardStats stats = dashboardService.buildFacultyDashboard(principal.getName());
        addDashboardAttributes(model, stats, false);
        return "dashboard";
    }

    @GetMapping("/audit/view")
    public String auditView(Model model) {
        model.addAttribute("submissions", submissionService.findAllForAuditorReview());
        model.addAttribute("reviewDecisionForm", new ReviewDecisionForm());
        return "submission-review";
    }

    private void addDashboardAttributes(Model model, DashboardStats stats, boolean adminView) {
        model.addAttribute("stats", stats);
        model.addAttribute("adminView", adminView);
        model.addAttribute("chartLabels", stats.getCriteriaProgress().stream()
                .map(item -> item.getCriteriaTitle())
                .toList());
        model.addAttribute("chartValues", stats.getCriteriaProgress().stream()
                .map(item -> item.getCompletionPercentage())
                .toList());
        model.addAttribute("submissionLabels", List.of("Submitted", "Pending"));
        model.addAttribute("submissionValues", List.of(stats.getSubmittedCount(), stats.getPendingCount()));
    }
}
