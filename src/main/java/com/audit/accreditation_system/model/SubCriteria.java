package com.audit.accreditation_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/*
 * SubCriteria entity:
 * Represents a measurable sub-item under one accreditation criterion.
 */
@Entity
@Table(name = "sub_criteria")
public class SubCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criteria_id", nullable = false)
    private Criteria criteria;

    protected SubCriteria() {
    }

    public SubCriteria(String title) {
        rename(title);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Criteria getCriteria() {
        return criteria;
    }

    public Long getCriteriaId() {
        return criteria == null ? null : criteria.getId();
    }

    public void rename(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Sub-criteria title is required");
        }
        this.title = title.trim();
    }

    void assignTo(Criteria criteria) {
        this.criteria = criteria;
    }
}
