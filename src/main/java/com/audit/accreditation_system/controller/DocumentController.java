package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.model.Document;
import com.audit.accreditation_system.model.DocumentUploadForm;
import com.audit.accreditation_system.service.CriteriaService;
import com.audit.accreditation_system.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/*
 * Controller layer:
 * Faculty users upload documents. Admin users view and download uploaded files.
 */
@Controller
public class DocumentController {

    private final DocumentService documentService;
    private final CriteriaService criteriaService;

    public DocumentController(DocumentService documentService, CriteriaService criteriaService) {
        this.documentService = documentService;
        this.criteriaService = criteriaService;
    }

    @GetMapping("/faculty/documents/upload")
    public String uploadForm(Model model) {
        model.addAttribute("criteriaList", criteriaService.findAllCriteria());
        model.addAttribute("documentUploadForm", new DocumentUploadForm());
        return "document-upload";
    }

    @PostMapping("/faculty/documents/upload")
    public String uploadDocument(
            @RequestParam Long criteriaId,
            @RequestParam MultipartFile file,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            documentService.uploadDocument(criteriaId, principal.getName(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Document uploaded successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/faculty/documents/upload";
    }

    @GetMapping("/admin/documents")
    public String documentList(Model model) {
        model.addAttribute("documents", documentService.findAllDocuments());
        return "document-list";
    }

    @GetMapping("/admin/documents/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Document document = documentService.findDocument(id);
        Resource resource = documentService.loadDocumentResource(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getName() + "\"")
                .body(resource);
    }
}
