package com.audit.accreditation_system.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/*
 * Criteria entity:
 * Represents a main accreditation criterion and owns its sub-criteria.
 */
@Entity
@Table(name = "criteria")
public class Criteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @OneToMany(mappedBy = "criteria", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private final List<SubCriteria> subCriteria = new ArrayList<>();

    protected Criteria() {
    }

    public Criteria(String title, String description) {
        updateDetails(title, description);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<SubCriteria> getSubCriteria() {
        return Collections.unmodifiableList(subCriteria);
    }

    public void updateDetails(String title, String description) {
        this.title = requireText(title, "Criteria title is required");
        this.description = requireText(description, "Criteria description is required");
    }

    public SubCriteria addSubCriteria(String title) {
        SubCriteria child = new SubCriteria(title);
        child.assignTo(this);
        subCriteria.add(child);
        return child;
    }

    public void removeSubCriteria(Long subCriteriaId) {
        Iterator<SubCriteria> iterator = subCriteria.iterator();
        while (iterator.hasNext()) {
            SubCriteria item = iterator.next();
            if (Objects.equals(item.getId(), subCriteriaId)) {
                item.assignTo(null);
                iterator.remove();
                return;
            }
        }
    }

    public boolean hasSubCriteria() {
        return !subCriteria.isEmpty();
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
