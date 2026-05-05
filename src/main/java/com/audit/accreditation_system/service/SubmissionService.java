package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.model.Submission;
import com.audit.accreditation_system.model.SubmissionStatus;
import com.audit.accreditation_system.model.User;
import com.audit.accreditation_system.repository.CriteriaRepository;
import com.audit.accreditation_system.repository.SubmissionRepository;
import com.audit.accreditation_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * Service layer:
 * Owns submission workflow rules and status transitions.
 */
@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final CriteriaRepository criteriaRepository;
    private final UserRepository userRepository;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            CriteriaRepository criteriaRepository,
            UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.criteriaRepository = criteriaRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Submission> findFacultySubmissions(String username) {
        return submissionRepository.findBySubmittedBy_UsernameOrderByIdDesc(username);
    }

    @Transactional(readOnly = true)
    public List<Submission> findSubmittedForReview() {
        return submissionRepository.findByStatusOrderByIdDesc(SubmissionStatus.SUBMITTED);
    }

    @Transactional(readOnly = true)
    public List<Submission> findAllForAuditorReview() {
        return submissionRepository.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Submission findSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found: " + id));
    }

    @Transactional(readOnly = true)
    public Submission findFacultySubmission(Long id, String username) {
        Submission submission = findSubmission(id);
        ensureOwner(submission, username);
        return submission;
    }

    @Transactional
    public Submission saveDraft(Long criteriaId, String comments, String username) {
        Criteria criteria = findCriteria(criteriaId);
        User submittedBy = findUser(username);
        Submission submission = new Submission(criteria, submittedBy, comments);
        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission updateDraft(Long id, Long criteriaId, String comments, String username) {
        Submission submission = findFacultySubmission(id, username);
        submission.updateDraft(findCriteria(criteriaId), comments);
        return submission;
    }

    @Transactional
    public Submission submitDraft(Long id, String username) {
        Submission submission = findFacultySubmission(id, username);
        submission.submit();
        return submission;
    }

    @Transactional
    public Submission createAndSubmit(Long criteriaId, String comments, String username) {
        Submission submission = saveDraft(criteriaId, comments, username);
        submission.submit();
        return submission;
    }

    @Transactional
    public Submission approveByAuditor(Long id, String comments) {
        Submission submission = findSubmission(id);
        submission.approveByAuditor(comments);
        return submission;
    }

    @Transactional
    public Submission rejectByAuditor(Long id, String comments) {
        Submission submission = findSubmission(id);
        submission.rejectByAuditor(comments);
        return submission;
    }

    private Criteria findCriteria(Long criteriaId) {
        return criteriaRepository.findById(criteriaId)
                .orElseThrow(() -> new IllegalArgumentException("Criteria not found: " + criteriaId));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    private void ensureOwner(Submission submission, String username) {
        if (!submission.getSubmittedByUsername().equals(username)) {
            throw new IllegalArgumentException("Submission does not belong to current user");
        }
    }
}
