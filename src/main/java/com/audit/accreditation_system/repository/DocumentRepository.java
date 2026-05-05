package com.audit.accreditation_system.repository;

import com.audit.accreditation_system.model.Document;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 * Repository layer:
 * Provides persistence operations for uploaded document metadata.
 */
public interface DocumentRepository extends JpaRepository<Document, Long> {

    boolean existsByCriteria_Id(Long criteriaId);

    @Override
    @EntityGraph(attributePaths = {"criteria", "uploadedBy"})
    List<Document> findAll();

    @Override
    @EntityGraph(attributePaths = {"criteria", "uploadedBy"})
    Optional<Document> findById(Long id);
}
