package com.audit.accreditation_system.repository;

import com.audit.accreditation_system.model.Criteria;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 * Repository layer:
 * Provides persistence operations for accreditation criteria.
 */
public interface CriteriaRepository extends JpaRepository<Criteria, Long> {

    @Override
    @EntityGraph(attributePaths = "subCriteria")
    List<Criteria> findAll();

    @Override
    @EntityGraph(attributePaths = "subCriteria")
    Optional<Criteria> findById(Long id);
}
