package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.model.Document;
import com.audit.accreditation_system.model.Submission;
import com.audit.accreditation_system.repository.CriteriaRepository;
import com.audit.accreditation_system.repository.DocumentRepository;
import com.audit.accreditation_system.repository.SubmissionRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/*
 * Service layer:
 * Generates accreditation PDF reports from criteria, submissions, and documents.
 */
@Service
public class ReportService {

    private final CriteriaRepository criteriaRepository;
    private final SubmissionRepository submissionRepository;
    private final DocumentRepository documentRepository;

    public ReportService(
            CriteriaRepository criteriaRepository,
            SubmissionRepository submissionRepository,
            DocumentRepository documentRepository) {
        this.criteriaRepository = criteriaRepository;
        this.submissionRepository = submissionRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateAccreditationReport() {
        List<Criteria> criteriaList = criteriaRepository.findAll();
        List<Submission> submissions = submissionRepository.findAll();
        List<Document> documents = documentRepository.findAll();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(writer);

        try (com.itextpdf.layout.Document report = new com.itextpdf.layout.Document(pdfDocument, PageSize.A4)) {
            report.add(new Paragraph("Academic Accreditation Report")
                    .setFontSize(18));
            report.add(new Paragraph("Generated on: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))));
            report.add(new Paragraph(" "));

            for (Criteria criteria : criteriaList) {
                addCriteriaSection(report, criteria, submissions, documents);
            }
        }

        return outputStream.toByteArray();
    }

    private void addCriteriaSection(
            com.itextpdf.layout.Document report,
            Criteria criteria,
            List<Submission> submissions,
            List<Document> documents) {
        report.add(new Paragraph(criteria.getTitle())
                .setFontSize(14));
        report.add(new Paragraph(criteria.getDescription()));

        addSubmissionTable(report, criteria, submissions);
        addDocumentTable(report, criteria, documents);
        report.add(new Paragraph(" "));
    }

    private void addSubmissionTable(
            com.itextpdf.layout.Document report,
            Criteria criteria,
            List<Submission> submissions) {
        report.add(new Paragraph("Submissions"));

        List<Submission> criteriaSubmissions = submissions.stream()
                .filter(submission -> criteria.getId().equals(submission.getCriteriaId()))
                .toList();

        if (criteriaSubmissions.isEmpty()) {
            report.add(new Paragraph("No submissions available."));
            return;
        }

        Table table = new Table(UnitValue.createPercentArray(new float[]{25, 20, 55}))
                .useAllAvailableWidth();
        addHeader(table, "Submitted By");
        addHeader(table, "Status");
        addHeader(table, "Comments");

        for (Submission submission : criteriaSubmissions) {
            table.addCell(value(submission.getSubmittedByUsername()));
            table.addCell(value(submission.getStatus().name()));
            table.addCell(value(submission.getComments()));
        }

        report.add(table);
    }

    private void addDocumentTable(
            com.itextpdf.layout.Document report,
            Criteria criteria,
            List<Document> documents) {
        report.add(new Paragraph("Documents"));

        List<Document> criteriaDocuments = documents.stream()
                .filter(document -> criteria.getId().equals(document.getCriteriaId()))
                .toList();

        if (criteriaDocuments.isEmpty()) {
            report.add(new Paragraph("No documents uploaded."));
            return;
        }

        Table table = new Table(UnitValue.createPercentArray(new float[]{35, 25, 40}))
                .useAllAvailableWidth();
        addHeader(table, "Document");
        addHeader(table, "Uploaded By");
        addHeader(table, "Stored Path");

        for (Document document : criteriaDocuments) {
            table.addCell(value(document.getName()));
            table.addCell(value(document.getUploadedByUsername()));
            table.addCell(value(document.getFilePath()));
        }

        report.add(table);
    }

    private void addHeader(Table table, String text) {
        table.addHeaderCell(new Cell()
                .add(new Paragraph(text))
                .setBackgroundColor(ColorConstants.LIGHT_GRAY));
    }

    private Cell value(String text) {
        return new Cell().add(new Paragraph(text == null || text.isBlank() ? "-" : text));
    }
}
