package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.ReviewDecisionForm;
import com.audit.accreditation_system.service.SubmissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * Controller layer:
 * Auditor users own submission review decisions.
 */
@Controller
public class AuditorSubmissionController {

    private final SubmissionService submissionService;

    public AuditorSubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping("/audit/submissions")
    public String reviewQueue(Model model) {
        model.addAttribute("submissions", submissionService.findAllForAuditorReview());
        model.addAttribute("reviewDecisionForm", new ReviewDecisionForm());
        return "submission-review";
    }

    @PostMapping("/audit/submissions/{id}/approve")
    public String approveSubmission(
            @PathVariable Long id,
            @RequestParam(required = false) String comments,
            RedirectAttributes redirectAttributes) {
        try {
            submissionService.approveByAuditor(id, comments);
            redirectAttributes.addFlashAttribute("successMessage", "Submission approved.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/audit/submissions";
    }

    @PostMapping("/audit/submissions/{id}/reject")
    public String rejectSubmission(
            @PathVariable Long id,
            @RequestParam(required = false) String comments,
            RedirectAttributes redirectAttributes) {
        try {
            submissionService.rejectByAuditor(id, comments);
            redirectAttributes.addFlashAttribute("successMessage", "Submission rejected.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/audit/submissions";
    }
}
