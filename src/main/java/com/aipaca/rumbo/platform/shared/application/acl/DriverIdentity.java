package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.Optional;

public interface DriverIdentity {
    Optional<Long> findDriverProfileId(Long accountId);
}