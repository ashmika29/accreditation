package com.audit.accreditation_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/*
 * Submission entity:
 * Represents a faculty workflow item for one accreditation criterion.
 */
@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criteria_id", nullable = false)
    private Criteria criteria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SubmissionStatus status;

    @Column(length = 1000)
    private String comments;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by", nullable = false)
    private User submittedBy;

    protected Submission() {
    }

    public Submission(Criteria criteria, User submittedBy, String comments) {
        this.criteria = criteria;
        this.submittedBy = submittedBy;
        this.status = SubmissionStatus.DRAFT;
        updateComments(comments);
    }

    public Long getId() {
        return id;
    }

    public Criteria getCriteria() {
        return criteria;
    }

    public Long getCriteriaId() {
        return criteria == null ? null : criteria.getId();
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public String getComments() {
        return comments;
    }

    public User getSubmittedBy() {
        return submittedBy;
    }

    public String getSubmittedByUsername() {
        return submittedBy == null ? "" : submittedBy.getUsername();
    }

    public boolean isDraft() {
        return status == SubmissionStatus.DRAFT;
    }

    public boolean isSubmitted() {
        return status == SubmissionStatus.SUBMITTED;
    }

    public void updateDraft(Criteria criteria, String comments) {
        requireDraft();
        this.criteria = criteria;
        updateComments(comments);
    }

    public void submit() {
        if (status == SubmissionStatus.APPROVED) {
            throw new IllegalStateException("Approved submissions cannot be resubmitted");
        }
        status = SubmissionStatus.SUBMITTED;
    }

    public void approveByAuditor(String comments) {
        requireSubmitted();
        updateComments(comments);
        status = SubmissionStatus.APPROVED;
    }

    public void rejectByAuditor(String comments) {
        requireSubmitted();
        updateComments(comments);
        status = SubmissionStatus.REJECTED;
    }

    private void updateComments(String comments) {
        this.comments = comments == null ? "" : comments.trim();
    }

    private void requireDraft() {
        if (!isDraft()) {
            throw new IllegalStateException("Only draft submissions can be edited");
        }
    }

    private void requireSubmitted() {
        if (!isSubmitted()) {
            throw new IllegalStateException("Only submitted items can be reviewed");
        }
    }
}
