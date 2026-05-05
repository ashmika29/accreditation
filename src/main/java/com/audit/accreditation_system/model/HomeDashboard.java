package com.audit.accreditation_system.model;

/*
 * Model layer:
 * Represents data passed between services, controllers, repositories, and views.
 */
public class HomeDashboard {

    private final String message;

    public HomeDashboard(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
