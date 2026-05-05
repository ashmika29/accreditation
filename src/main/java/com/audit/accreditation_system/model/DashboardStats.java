package com.audit.accreditation_system.model;

import java.util.List;

/*
 * Dashboard view model:
 * Aggregates counts and chart-ready criteria progress values.
 */
public class DashboardStats {

    private final String title;
    private final int totalCriteria;
    private final int submittedCount;
    private final int pendingCount;
    private final int approvedCount;
    private final int rejectedCount;
    private final List<CriteriaProgress> criteriaProgress;

    public DashboardStats(
            String title,
            int totalCriteria,
            int submittedCount,
            int pendingCount,
            int approvedCount,
            int rejectedCount,
            List<CriteriaProgress> criteriaProgress) {
        this.title = title;
        this.totalCriteria = totalCriteria;
        this.submittedCount = submittedCount;
        this.pendingCount = pendingCount;
        this.approvedCount = approvedCount;
        this.rejectedCount = rejectedCount;
        this.criteriaProgress = List.copyOf(criteriaProgress);
    }

    public String getTitle() {
        return title;
    }

    public int getTotalCriteria() {
        return totalCriteria;
    }

    public int getSubmittedCount() {
        return submittedCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getApprovedCount() {
        return approvedCount;
    }

    public int getRejectedCount() {
        return rejectedCount;
    }

    public List<CriteriaProgress> getCriteriaProgress() {
        return criteriaProgress;
    }
}
