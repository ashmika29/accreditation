package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.model.CriteriaForm;
import com.audit.accreditation_system.model.SubCriteriaForm;
import com.audit.accreditation_system.service.CriteriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * Controller layer:
 * Admins manage criteria. Faculty users receive read-only access.
 */
@Controller
public class CriteriaController {

    private final CriteriaService criteriaService;

    public CriteriaController(CriteriaService criteriaService) {
        this.criteriaService = criteriaService;
    }

    @GetMapping("/admin/criteria")
    public String adminCriteriaList(Model model) {
        addCriteriaListAttributes(model, false);
        return "criteria-list";
    }

    @GetMapping("/faculty/criteria")
    public String facultyCriteriaList(Model model) {
        addCriteriaListAttributes(model, true);
        return "criteria-list";
    }

    @GetMapping("/admin/criteria/new")
    public String newCriteriaForm(Model model) {
        model.addAttribute("criteriaForm", new CriteriaForm());
        model.addAttribute("formAction", "/admin/criteria");
        model.addAttribute("pageTitle", "Create Criteria");
        return "criteria-form";
    }

    @PostMapping("/admin/criteria")
    public String createCriteria(@ModelAttribute CriteriaForm criteriaForm) {
        criteriaService.createCriteria(criteriaForm.getTitle(), criteriaForm.getDescription());
        return "redirect:/admin/criteria";
    }

    @GetMapping("/admin/criteria/{id}/edit")
    public String editCriteriaForm(@PathVariable Long id, Model model) {
        Criteria criteria = criteriaService.findCriteria(id);
        model.addAttribute("criteriaForm", new CriteriaForm(criteria));
        model.addAttribute("formAction", "/admin/criteria/" + id);
        model.addAttribute("pageTitle", "Update Criteria");
        return "criteria-form";
    }

    @PostMapping("/admin/criteria/{id}")
    public String updateCriteria(
            @PathVariable Long id,
            @ModelAttribute CriteriaForm criteriaForm) {
        criteriaService.updateCriteria(id, criteriaForm.getTitle(), criteriaForm.getDescription());
        return "redirect:/admin/criteria";
    }

    @PostMapping("/admin/criteria/{id}/delete")
    public String deleteCriteria(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            criteriaService.deleteCriteria(id);
            redirectAttributes.addFlashAttribute("successMessage", "Criteria deleted successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/admin/criteria";
    }

    @PostMapping("/admin/criteria/{id}/sub-criteria")
    public String addSubCriteria(
            @PathVariable Long id,
            @RequestParam String title) {
        criteriaService.addSubCriteria(id, title);
        return "redirect:/admin/criteria";
    }

    @PostMapping("/admin/criteria/{criteriaId}/sub-criteria/{subCriteriaId}/delete")
    public String deleteSubCriteria(
            @PathVariable Long criteriaId,
            @PathVariable Long subCriteriaId) {
        criteriaService.removeSubCriteria(criteriaId, subCriteriaId);
        return "redirect:/admin/criteria";
    }

    private void addCriteriaListAttributes(Model model, boolean readOnly) {
        model.addAttribute("criteriaList", criteriaService.findAllCriteria());
        model.addAttribute("readOnly", readOnly);
        model.addAttribute("criteriaForm", new CriteriaForm());
        model.addAttribute("subCriteriaForm", new SubCriteriaForm());
    }
}
