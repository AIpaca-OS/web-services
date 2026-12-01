package com.aipaca.rumbo.platform.shared.domain.model.events;

import java.util.List;

/**
 * Integration event raised when a route is published.
 *
 * @param routeId the published route identifier
 * @param routeName the published route name
 * @param studentIds the assigned student identifiers
 */
public record RoutePublishedEvent(
        Long routeId,
        String routeName,
        List<Long> studentIds
) {
    public RoutePublishedEvent {
        studentIds = List.copyOf(studentIds);
    }
}