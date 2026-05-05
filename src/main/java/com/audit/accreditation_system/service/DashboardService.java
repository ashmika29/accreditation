package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.model.CriteriaProgress;
import com.audit.accreditation_system.model.DashboardStats;
import com.audit.accreditation_system.model.Submission;
import com.audit.accreditation_system.model.SubmissionStatus;
import com.audit.accreditation_system.repository.CriteriaRepository;
import com.audit.accreditation_system.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Service layer:
 * Builds role-specific dashboard statistics from criteria and submission data.
 */
@Service
public class DashboardService {

    private final CriteriaRepository criteriaRepository;
    private final SubmissionRepository submissionRepository;

    public DashboardService(CriteriaRepository criteriaRepository, SubmissionRepository submissionRepository) {
        this.criteriaRepository = criteriaRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats buildAdminDashboard() {
        List<Criteria> criteriaList = criteriaRepository.findAll();
        List<Submission> submissions = submissionRepository.findAll();

        List<CriteriaProgress> progress = criteriaList.stream()
                .map(criteria -> buildAdminCriteriaProgress(criteria, submissions))
                .toList();

        int approvedCount = countByStatus(submissions, SubmissionStatus.APPROVED);
        int rejectedCount = countByStatus(submissions, SubmissionStatus.REJECTED);
        int submittedCount = countByStatus(submissions, SubmissionStatus.SUBMITTED);
        int pendingCount = (int) progress.stream()
                .filter(item -> item.getCompletionPercentage() < 100)
                .count();

        return new DashboardStats(
                "Admin Dashboard",
                criteriaList.size(),
                submittedCount,
                pendingCount,
                approvedCount,
                rejectedCount,
                progress);
    }

    @Transactional(readOnly = true)
    public DashboardStats buildFacultyDashboard(String username) {
        List<Criteria> criteriaList = criteriaRepository.findAll();
        List<Submission> submissions = submissionRepository.findBySubmittedBy_UsernameOrderByIdDesc(username);
        Map<Long, Submission> latestByCriteria = latestSubmissionByCriteria(submissions);

        List<CriteriaProgress> progress = criteriaList.stream()
                .map(criteria -> buildFacultyCriteriaProgress(criteria, latestByCriteria.get(criteria.getId())))
                .toList();

        int approvedCount = countByStatus(submissions, SubmissionStatus.APPROVED);
        int rejectedCount = countByStatus(submissions, SubmissionStatus.REJECTED);
        int submittedCount = countByStatus(submissions, SubmissionStatus.SUBMITTED);
        int pendingCount = (int) progress.stream()
                .filter(item -> item.getCompletionPercentage() < 100)
                .count();

        return new DashboardStats(
                "Faculty Progress",
                criteriaList.size(),
                submittedCount,
                pendingCount,
                approvedCount,
                rejectedCount,
                progress);
    }

    private CriteriaProgress buildAdminCriteriaProgress(Criteria criteria, List<Submission> submissions) {
        List<Submission> criteriaSubmissions = submissions.stream()
                .filter(submission -> criteria.getId().equals(submission.getCriteriaId()))
                .toList();

        if (criteriaSubmissions.isEmpty()) {
            return new CriteriaProgress(criteria.getTitle(), 0, "Pending");
        }

        long approved = criteriaSubmissions.stream()
                .filter(submission -> submission.getStatus() == SubmissionStatus.APPROVED)
                .count();
        int percentage = (int) Math.round((approved * 100.0) / criteriaSubmissions.size());
        return new CriteriaProgress(criteria.getTitle(), percentage, percentage == 100 ? "Complete" : "In Progress");
    }

    private CriteriaProgress buildFacultyCriteriaProgress(Criteria criteria, Submission submission) {
        if (submission == null) {
            return new CriteriaProgress(criteria.getTitle(), 0, "Pending");
        }

        return switch (submission.getStatus()) {
            case DRAFT -> new CriteriaProgress(criteria.getTitle(), 25, "Draft");
            case SUBMITTED -> new CriteriaProgress(criteria.getTitle(), 60, "Submitted");
            case REJECTED -> new CriteriaProgress(criteria.getTitle(), 40, "Rejected");
            case APPROVED -> new CriteriaProgress(criteria.getTitle(), 100, "Approved");
        };
    }

    private Map<Long, Submission> latestSubmissionByCriteria(List<Submission> submissions) {
        Map<Long, Submission> latestByCriteria = new HashMap<>();
        submissions.stream()
                .sorted(Comparator.comparing(Submission::getId).reversed())
                .forEach(submission -> latestByCriteria.putIfAbsent(submission.getCriteriaId(), submission));
        return latestByCriteria;
    }

    private int countByStatus(List<Submission> submissions, SubmissionStatus status) {
        return (int) submissions.stream()
                .filter(submission -> submission.getStatus() == status)
                .count();
    }
}
