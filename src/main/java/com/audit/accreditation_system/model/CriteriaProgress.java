package com.audit.accreditation_system.model;

/*
 * Dashboard view model:
 * Holds completion information for one criteria row/chart item.
 */
public class CriteriaProgress {

    private final String criteriaTitle;
    private final int completionPercentage;
    private final String statusLabel;

    public CriteriaProgress(String criteriaTitle, int completionPercentage, String statusLabel) {
        this.criteriaTitle = criteriaTitle;
        this.completionPercentage = completionPercentage;
        this.statusLabel = statusLabel;
    }

    public String getCriteriaTitle() {
        return criteriaTitle;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public String getStatusLabel() {
        return statusLabel;
    }
}
