package com.aipaca.rumbo.platform.shared.infrastructure.security;

import com.aipaca.rumbo.platform.shared.application.acl.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JourneyVisibilityTests {

    private final AccountIdentity accounts =
            mock(AccountIdentity.class);

    private final DriverIdentity drivers =
            mock(DriverIdentity.class);

    private final ProfileIdentity profiles =
            mock(ProfileIdentity.class);

    private final AuthorizedTutors tutors =
            mock(AuthorizedTutors.class);

    private final JourneyVisibility visibility =
            new JourneyVisibility(accounts, drivers, profiles, tutors);

    private UsernamePasswordAuthenticationToken actor(String role) {
        return new UsernamePasswordAuthenticationToken(
                "test-user", "",
                List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    void driverCanReadOwnJourney() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(drivers.findDriverProfileId(10L))
                .thenReturn(Optional.of(2L));

        assertTrue(visibility.canRead(
                actor("ROLE_DRIVER"), 2L, List.of(1L)));
    }

    @Test
    void driverCannotReadForeignJourney() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(drivers.findDriverProfileId(10L))
                .thenReturn(Optional.of(2L));

        assertFalse(visibility.canRead(
                actor("ROLE_DRIVER"), 9L, List.of(1L)));
    }

    @Test
    void authorizedTutorCanReadRelatedJourney() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(profiles.findProfileId(10L))
                .thenReturn(Optional.of(1L));
        when(tutors.findByStudentId(5L))
                .thenReturn(List.of(1L));

        assertTrue(visibility.canRead(
                actor("ROLE_TUTOR"), 2L, List.of(5L)));
    }

    @Test
    void unrelatedTutorCannotReadJourney() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(profiles.findProfileId(10L))
                .thenReturn(Optional.of(1L));
        when(tutors.findByStudentId(5L))
                .thenReturn(List.of(99L));

        assertFalse(visibility.canRead(
                actor("ROLE_TUTOR"), 2L, List.of(5L)));
    }

    @Test
    void unauthenticatedActorCannotReadJourney() {
        assertFalse(visibility.canRead(
                null, 2L, List.of(5L)));
    }
}