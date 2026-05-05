package com.audit.accreditation_system.repository;

import com.audit.accreditation_system.model.Submission;
import com.audit.accreditation_system.model.SubmissionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 * Repository layer:
 * Provides persistence access for submission workflow records.
 */
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    @EntityGraph(attributePaths = {"criteria", "submittedBy"})
    List<Submission> findBySubmittedBy_UsernameOrderByIdDesc(String username);

    @EntityGraph(attributePaths = {"criteria", "submittedBy"})
    List<Submission> findByStatusOrderByIdDesc(SubmissionStatus status);

    @EntityGraph(attributePaths = {"criteria", "submittedBy"})
    List<Submission> findAllByOrderByIdDesc();

    boolean existsByCriteria_Id(Long criteriaId);

    @Override
    @EntityGraph(attributePaths = {"criteria", "submittedBy"})
    List<Submission> findAll();

    @Override
    @EntityGraph(attributePaths = {"criteria", "submittedBy"})
    Optional<Submission> findById(Long id);
}
