package com.audit.accreditation_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/*
 * Document entity:
 * Stores metadata for uploaded accreditation evidence files.
 */
@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 1000)
    private String filePath;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criteria_id", nullable = false)
    private Criteria criteria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    protected Document() {
    }

    public Document(String name, String filePath, Criteria criteria, User uploadedBy) {
        rename(name);
        this.filePath = requireText(filePath, "File path is required");
        this.criteria = criteria;
        this.uploadedBy = uploadedBy;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFilePath() {
        return filePath;
    }

    public Criteria getCriteria() {
        return criteria;
    }

    public Long getCriteriaId() {
        return criteria == null ? null : criteria.getId();
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public String getUploadedByUsername() {
        return uploadedBy == null ? "" : uploadedBy.getUsername();
    }

    public void rename(String name) {
        this.name = requireText(name, "Document name is required");
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
