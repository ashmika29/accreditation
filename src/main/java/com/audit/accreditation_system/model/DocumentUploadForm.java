package com.audit.accreditation_system.model;

import org.springframework.web.multipart.MultipartFile;

/*
 * Form model for faculty document uploads.
 */
public class DocumentUploadForm {

    private Long criteriaId;
    private MultipartFile file;

    public Long getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(Long criteriaId) {
        this.criteriaId = criteriaId;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
