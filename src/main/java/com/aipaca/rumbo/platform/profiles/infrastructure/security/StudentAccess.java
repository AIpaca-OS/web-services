package com.aipaca.rumbo.platform.profiles.infrastructure.security;

import com.aipaca.rumbo.platform.profiles.application.queryservices.ServiceEnrollmentQueryService;
import com.aipaca.rumbo.platform.profiles.domain.model.queries.GetAllStudentsByDriverIdQuery;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.infrastructure.security.RumboActor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class StudentAccess {

    private final RumboActor actor;
    private final AuthorizedTutors tutors;
    private final ServiceEnrollmentQueryService enrollments;

    public StudentAccess(RumboActor actor,
                         AuthorizedTutors tutors,
                         ServiceEnrollmentQueryService enrollments) {
        this.actor = actor;
        this.tutors = tutors;
        this.enrollments = enrollments;
    }

    public boolean isTutor(Authentication authentication, Long studentId) {
        return studentId != null
                && actor.profileId(authentication)
                    .filter(id -> tutors.findByStudentId(studentId).contains(id))
                    .isPresent();
    }

    public boolean canRead(Authentication authentication, Long studentId) {
        if (studentId == null) return false;
        if (isTutor(authentication, studentId)) return true;

        return actor.profileId(authentication)
                .filter(id -> actor.ownsDriver(authentication, id))
                .map(id -> enrollments.handle(
                    new GetAllStudentsByDriverIdQuery(id))
                    .stream()
                    .anyMatch(student -> studentId.equals(student.getId())))
                .orElse(false);
    }
}
