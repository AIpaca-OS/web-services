package com.aipaca.rumbo.platform.notifications.infrastructure.security;

import com.aipaca.rumbo.platform.notifications.application.queryservices.NotificationQueryService;
import com.aipaca.rumbo.platform.notifications.domain.model.queries.GetNotificationByIdQuery;
import com.aipaca.rumbo.platform.shared.infrastructure.security.RumboActor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class NotificationAccess {

    private final NotificationQueryService queries;
    private final RumboActor actor;

    public NotificationAccess(NotificationQueryService queries, RumboActor actor) {
        this.queries = queries;
        this.actor = actor;
    }

    public boolean isOwner(Authentication authentication, Long id) {
        if (id == null || id <= 0) return false;

        return queries.handle(new GetNotificationByIdQuery(id))
                .map(resource -> actor.ownsProfile(authentication,
                    resource.getRecipientProfileIdValue()))
                .orElse(false);
    }
}
