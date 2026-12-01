package com.aipaca.rumbo.platform.billing.infrastructure.security;

import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class BillingDriverAccess {

    private final AccountIdentity accountIdentity;
    private final DriverIdentity driverIdentity;

    public BillingDriverAccess(
            AccountIdentity accountIdentity,
            DriverIdentity driverIdentity) {
        this.accountIdentity = accountIdentity;
        this.driverIdentity = driverIdentity;
    }

    public boolean isOwner(
            Authentication authentication,
            Long requestedDriverId) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || requestedDriverId == null
                || requestedDriverId <= 0) {
            return false;
        }

        var isDriver = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_DRIVER"));

        if (!isDriver) {
            return false;
        }

        return accountIdentity
                .findIdByUsername(authentication.getName())
                .flatMap(driverIdentity::findDriverProfileId)
                .filter(requestedDriverId::equals)
                .isPresent();
    }
}