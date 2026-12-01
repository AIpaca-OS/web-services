package com.aipaca.rumbo.platform.iam.interfaces.acl;

import com.aipaca.rumbo.platform.iam.application.queryservices.UserQueryService;
import com.aipaca.rumbo.platform.iam.domain.model.aggregates.User;
import com.aipaca.rumbo.platform.iam.domain.model.queries.GetUserByUsernameQuery;
import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class IamContextFacade implements AccountIdentity {

    private final UserQueryService userQueryService;

    public IamContextFacade(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    @Override
    public Optional<Long> findIdByUsername(String username) {
        return userQueryService.handle(
                new GetUserByUsernameQuery(username))
                .map(User::getId);
    }
}