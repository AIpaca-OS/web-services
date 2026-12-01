package com.aipaca.rumbo.platform.shared.infrastructure.security;

import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.ProfileIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JourneyVisibility {

    private final AccountIdentity accounts;
    private final DriverIdentity drivers;
    private final ProfileIdentity profiles;
    private final AuthorizedTutors tutors;

    public JourneyVisibility(
            AccountIdentity accounts,
            DriverIdentity drivers,
            ProfileIdentity profiles,
            AuthorizedTutors tutors) {
        this.accounts = accounts;
        this.drivers = drivers;
        this.profiles = profiles;
        this.tutors = tutors;
    }

    public boolean hasRole(Authentication auth, String role) {
        return auth != null
                && auth.isAuthenticated()
                && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    public Optional<Long> driverId(Authentication auth) {
        if (!hasRole(auth, "ROLE_DRIVER")) {
            return Optional.empty();
        }
        return accounts.findIdByUsername(auth.getName())
                .flatMap(drivers::findDriverProfileId);
    }

    public Optional<Long> tutorId(Authentication auth) {
        if (!hasRole(auth, "ROLE_TUTOR")) {
            return Optional.empty();
        }
        return accounts.findIdByUsername(auth.getName())
                .flatMap(profiles::findProfileId);
    }

    public boolean ownsDriver(Authentication auth, Long driverId) {
        return driverId != null
                && driverId(auth).filter(driverId::equals).isPresent();
    }

    public boolean isTutorOf(Authentication auth, Long studentId) {
        return studentId != null
                && tutorId(auth)
                .filter(id -> tutors.findByStudentId(studentId).contains(id))
                .isPresent();
    }

    public boolean canRead(
            Authentication auth,
            Long driverId,
            List<Long> studentIds) {
        return ownsDriver(auth, driverId)
                || studentIds.stream().anyMatch(id -> isTutorOf(auth, id));
    }
}