package com.audit.accreditation_system.repository;

import com.audit.accreditation_system.model.SubCriteria;
import org.springframework.data.jpa.repository.JpaRepository;

/*
 * Repository layer:
 * Provides persistence operations for sub-criteria when direct access is needed.
 */
public interface SubCriteriaRepository extends JpaRepository<SubCriteria, Long> {
}
