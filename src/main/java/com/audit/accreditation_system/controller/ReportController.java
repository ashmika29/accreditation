package com.audit.accreditation_system.controller;

import com.audit.accreditation_system.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Controller layer:
 * Exposes admin report downloads.
 */
@Controller
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/admin/reports/accreditation")
    public ResponseEntity<byte[]> downloadAccreditationReport() {
        byte[] report = reportService.generateAccreditationReport();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"accreditation-report.pdf\"")
                .body(report);
    }
}
