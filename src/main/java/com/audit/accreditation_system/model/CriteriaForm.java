package com.audit.accreditation_system.model;

/*
 * Form model for Criteria create/update screens.
 */
public class CriteriaForm {

    private Long id;
    private String title;
    private String description;

    public CriteriaForm() {
    }

    public CriteriaForm(Criteria criteria) {
        this.id = criteria.getId();
        this.title = criteria.getTitle();
        this.description = criteria.getDescription();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
