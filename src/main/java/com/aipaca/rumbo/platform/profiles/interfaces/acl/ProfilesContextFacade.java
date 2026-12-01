package com.aipaca.rumbo.platform.profiles.interfaces.acl;

import com.aipaca.rumbo.platform.profiles.application.queryservices.StudentQueryService;
import com.aipaca.rumbo.platform.profiles.application.queryservices.ProfileQueryService;
import com.aipaca.rumbo.platform.profiles.domain.model.aggregates.Profile;
import com.aipaca.rumbo.platform.profiles.domain.model.entities.TutorStudentRelationship;
import com.aipaca.rumbo.platform.profiles.domain.model.queries.GetAllTutorStudentRelationshipsByStudentIdQuery;
import com.aipaca.rumbo.platform.profiles.domain.model.queries.GetProfileByAccountIdQuery;
import com.aipaca.rumbo.platform.profiles.domain.model.valueobjects.ProfileType;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.ProfileIdentity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProfilesContextFacade
        implements AuthorizedTutors, DriverIdentity, ProfileIdentity {

    private final StudentQueryService studentQueryService;
    private final ProfileQueryService profileQueryService;

    public ProfilesContextFacade(
            StudentQueryService studentQueryService,
            ProfileQueryService profileQueryService) {
        this.studentQueryService = studentQueryService;
        this.profileQueryService = profileQueryService;
    }

    @Override
    public List<Long> findByStudentId(Long studentId) {
        return studentQueryService.handle(
                new GetAllTutorStudentRelationshipsByStudentIdQuery(studentId))
                .stream()
                .filter(TutorStudentRelationship::isAuthorized)
                .map(TutorStudentRelationship::getTutorProfileId)
                .distinct()
                .toList();
    }

    @Override
    public Optional<Long> findDriverProfileId(Long accountId) {
        return profileQueryService.handle(
                new GetProfileByAccountIdQuery(accountId))
                .filter(profile ->
                        profile.getProfileType() == ProfileType.DRIVER)
                .map(Profile::getId);
    }

    @Override
    public Optional<Long> findProfileId(Long accountId) {
        return profileQueryService.handle(
                new GetProfileByAccountIdQuery(accountId))
                .map(Profile::getId);
    }
}
