package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.Submission;
import com.audit.accreditation_system.model.SubmissionForm;
import com.audit.accreditation_system.service.CriteriaService;
import com.audit.accreditation_system.service.SubmissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/*
 * Controller layer:
 * Faculty users create drafts and submit work for auditor review.
 */
@Controller
public class SubmissionController {

    private final SubmissionService submissionService;
    private final CriteriaService criteriaService;

    public SubmissionController(SubmissionService submissionService, CriteriaService criteriaService) {
        this.submissionService = submissionService;
        this.criteriaService = criteriaService;
    }

    @GetMapping("/faculty/submissions")
    public String facultySubmissions(Model model, Principal principal) {
        model.addAttribute("submissions", submissionService.findFacultySubmissions(principal.getName()));
        model.addAttribute("submissionForm", new SubmissionForm());
        return "submission-list";
    }

    @GetMapping("/faculty/submissions/new")
    public String newSubmissionForm(Model model) {
        model.addAttribute("criteriaList", criteriaService.findAllCriteria());
        model.addAttribute("submission", null);
        model.addAttribute("submissionForm", new SubmissionForm());
        model.addAttribute("formAction", "/faculty/submissions");
        model.addAttribute("pageTitle", "Create Submission");
        return "submission-form";
    }

    @PostMapping("/faculty/submissions")
    public String createSubmission(
            @RequestParam Long criteriaId,
            @RequestParam(required = false) String comments,
            @RequestParam String action,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            if ("submit".equals(action)) {
                submissionService.createAndSubmit(criteriaId, comments, principal.getName());
                redirectAttributes.addFlashAttribute("successMessage", "Submission sent for review.");
            } else {
                submissionService.saveDraft(criteriaId, comments, principal.getName());
                redirectAttributes.addFlashAttribute("successMessage", "Draft saved.");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/faculty/submissions";
    }

    @GetMapping("/faculty/submissions/{id}/edit")
    public String editSubmissionForm(@PathVariable Long id, Model model, Principal principal) {
        Submission submission = submissionService.findFacultySubmission(id, principal.getName());
        model.addAttribute("criteriaList", criteriaService.findAllCriteria());
        model.addAttribute("submission", submission);
        model.addAttribute("submissionForm", new SubmissionForm(submission));
        model.addAttribute("formAction", "/faculty/submissions/" + id);
        model.addAttribute("pageTitle", "Edit Submission");
        return "submission-form";
    }

    @PostMapping("/faculty/submissions/{id}")
    public String updateSubmission(
            @PathVariable Long id,
            @RequestParam Long criteriaId,
            @RequestParam(required = false) String comments,
            @RequestParam String action,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            submissionService.updateDraft(id, criteriaId, comments, principal.getName());
            if ("submit".equals(action)) {
                submissionService.submitDraft(id, principal.getName());
                redirectAttributes.addFlashAttribute("successMessage", "Submission sent for review.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Draft updated.");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/faculty/submissions";
    }

    @PostMapping("/faculty/submissions/{id}/submit")
    public String submitDraft(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            submissionService.submitDraft(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Submission sent for review.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/faculty/submissions";
    }

}
