package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.Optional;

/**
 * Resolves the profile associated with an IAM account.
 */
public interface ProfileIdentity {

    Optional<Long> findProfileId(Long accountId);
}
