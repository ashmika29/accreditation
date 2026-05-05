package com.audit.accreditation_system.model;

/*
 * Form model for faculty submission create/update screens.
 */
public class SubmissionForm {

    private Long criteriaId;
    private String comments;

    public SubmissionForm() {
    }

    public SubmissionForm(Submission submission) {
        this.criteriaId = submission.getCriteriaId();
        this.comments = submission.getComments();
    }

    public Long getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(Long criteriaId) {
        this.criteriaId = criteriaId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
