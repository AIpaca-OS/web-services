package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.Optional;

public interface AccountIdentity {
    Optional<Long> findIdByUsername(String username);
}