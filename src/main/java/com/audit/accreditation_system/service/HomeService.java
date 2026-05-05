package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.HomeDashboard;
import org.springframework.stereotype.Service;

/*
 * Service layer:
 * Holds application/business logic so controllers stay focused on HTTP and views.
 */
@Service
public class HomeService {

    public HomeDashboard getHomeDashboard() {
        return new HomeDashboard("Academic Audit System Running");
    }
}
