package com.aipaca.rumbo.platform.profiles.interfaces.acl;

import com.aipaca.rumbo.platform.profiles.application.queryservices.ServiceEnrollmentQueryService;
import com.aipaca.rumbo.platform.profiles.domain.model.aggregates.ServiceEnrollment;
import com.aipaca.rumbo.platform.profiles.domain.model.queries.GetAllServiceEnrollmentsByDriverIdQuery;
import com.aipaca.rumbo.platform.profiles.domain.model.queries.GetAllStudentsByDriverIdQuery;
import com.aipaca.rumbo.platform.shared.application.acl.EligibleStudentCatalog;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EligibleStudentCatalogFacade
        implements EligibleStudentCatalog {

    private final ServiceEnrollmentQueryService enrollments;

    public EligibleStudentCatalogFacade(
            ServiceEnrollmentQueryService enrollments) {
        this.enrollments = enrollments;
    }

    @Override
    public List<StudentSummary> findByDriverId(Long driverId) {

        var accepted = enrollments.handle(
                new GetAllServiceEnrollmentsByDriverIdQuery(driverId))
                .stream()
                .filter(ServiceEnrollment::isActive)
                .map(ServiceEnrollment::getStudentId)
                .collect(Collectors.toSet());

        return enrollments.handle(
                new GetAllStudentsByDriverIdQuery(driverId))
                .stream()
                .filter(student -> accepted.contains(student.getId()))
                .map(student -> new StudentSummary(
                        student.getId(),
                        student.getName().firstName(),
                        student.getName().lastName(),
                        student.getStatus().name()))
                .toList();
    }
}