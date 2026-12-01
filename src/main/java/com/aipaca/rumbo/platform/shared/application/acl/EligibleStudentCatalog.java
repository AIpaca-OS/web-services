package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.List;

public interface EligibleStudentCatalog {

    record StudentSummary(
            Long id,
            String firstName,
            String lastName,
            String status) {
    }

    List<StudentSummary> findByDriverId(Long driverId);
}