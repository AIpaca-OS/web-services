package com.aipaca.rumbo.platform.shared.infrastructure.security;

import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.ProfileIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolves the authenticated actor using shared identity contracts.
 */
@Component
public class RumboActor {

    private final AccountIdentity accounts;
    private final ProfileIdentity profiles;
    private final DriverIdentity drivers;

    public RumboActor(AccountIdentity accounts,
                      ProfileIdentity profiles,
                      DriverIdentity drivers) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.drivers = drivers;
    }

    public Optional<Long> accountId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        return accounts.findIdByUsername(authentication.getName());
    }

    public Optional<Long> profileId(Authentication authentication) {
        return accountId(authentication).flatMap(profiles::findProfileId);
    }

    public boolean ownsAccount(Authentication authentication, Long id) {
        return id != null
                && accountId(authentication).filter(id::equals).isPresent();
    }

    public boolean ownsProfile(Authentication authentication, Long id) {
        return id != null
                && profileId(authentication).filter(id::equals).isPresent();
    }

    public boolean ownsDriver(Authentication authentication, Long id) {
        return id != null
                && accountId(authentication)
                    .flatMap(drivers::findDriverProfileId)
                    .filter(id::equals)
                    .isPresent();
    }
}
