package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.repository.CriteriaRepository;
import com.audit.accreditation_system.repository.DocumentRepository;
import com.audit.accreditation_system.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * Service layer:
 * Owns Criteria Management use cases and keeps controllers thin.
 */
@Service
public class CriteriaService {

    private final CriteriaRepository criteriaRepository;
    private final SubmissionRepository submissionRepository;
    private final DocumentRepository documentRepository;

    public CriteriaService(
            CriteriaRepository criteriaRepository,
            SubmissionRepository submissionRepository,
            DocumentRepository documentRepository) {
        this.criteriaRepository = criteriaRepository;
        this.submissionRepository = submissionRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional(readOnly = true)
    public List<Criteria> findAllCriteria() {
        return criteriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Criteria findCriteria(Long id) {
        return criteriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Criteria not found: " + id));
    }

    @Transactional
    public Criteria createCriteria(String title, String description) {
        return criteriaRepository.save(new Criteria(title, description));
    }

    @Transactional
    public Criteria updateCriteria(Long id, String title, String description) {
        Criteria criteria = findCriteria(id);
        criteria.updateDetails(title, description);
        return criteria;
    }

    @Transactional
    public void deleteCriteria(Long id) {
        if (submissionRepository.existsByCriteria_Id(id)) {
            throw new IllegalStateException("Cannot delete criteria because submissions are linked to it.");
        }

        if (documentRepository.existsByCriteria_Id(id)) {
            throw new IllegalStateException("Cannot delete criteria because documents are linked to it.");
        }

        criteriaRepository.deleteById(id);
    }

    @Transactional
    public Criteria addSubCriteria(Long criteriaId, String title) {
        Criteria criteria = findCriteria(criteriaId);
        criteria.addSubCriteria(title);
        return criteria;
    }

    @Transactional
    public Criteria removeSubCriteria(Long criteriaId, Long subCriteriaId) {
        Criteria criteria = findCriteria(criteriaId);
        criteria.removeSubCriteria(subCriteriaId);
        return criteria;
    }
}
