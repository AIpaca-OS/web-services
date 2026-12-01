package com.aipaca.rumbo.platform.billing.infrastructure.security;

import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BillingDriverAccessTests {

    private final AccountIdentity accounts = mock(AccountIdentity.class);
    private final DriverIdentity drivers = mock(DriverIdentity.class);
    private final BillingDriverAccess access =
            new BillingDriverAccess(accounts, drivers);

    private UsernamePasswordAuthenticationToken authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "test-user", "",
                List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    void ownerCanManageOwnSubscription() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(drivers.findDriverProfileId(10L))
                .thenReturn(Optional.of(2L));

        assertTrue(access.isOwner(authentication("ROLE_DRIVER"), 2L));
    }

    @Test
    void driverCannotManageAnotherDriversSubscription() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(drivers.findDriverProfileId(10L))
                .thenReturn(Optional.of(2L));

        assertFalse(access.isOwner(authentication("ROLE_DRIVER"), 9L));
    }

    @Test
    void tutorCannotManageDriverSubscriptions() {
        assertFalse(access.isOwner(authentication("ROLE_TUTOR"), 2L));
    }

    @Test
    void unauthenticatedRequestIsRejected() {
        assertFalse(access.isOwner(null, 2L));
    }

    @Test
    void driverWithoutProfileIsRejected() {
        when(accounts.findIdByUsername("test-user"))
                .thenReturn(Optional.of(10L));
        when(drivers.findDriverProfileId(10L))
                .thenReturn(Optional.empty());

        assertFalse(access.isOwner(authentication("ROLE_DRIVER"), 2L));
    }
}