package com.aipaca.rumbo.platform.trips.infrastructure.security;

import com.aipaca.rumbo.platform.trips.application.queryservices.TripQueryService;
import com.aipaca.rumbo.platform.trips.domain.model.queries.GetTripByIdQuery;
import com.aipaca.rumbo.platform.shared.infrastructure.security.RumboActor;
import com.aipaca.rumbo.platform.trips.domain.model.aggregates.Trip;
import com.aipaca.rumbo.platform.shared.infrastructure.security.JourneyVisibility;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class TripAccess {

    private final TripQueryService queries;
    private final RumboActor actor;
    private final JourneyVisibility visibility;

    public TripAccess(TripQueryService queries, RumboActor actor, JourneyVisibility visibility) {
        this.queries = queries;
        this.actor = actor;
        this.visibility = visibility;
    }

    public boolean isOwner(Authentication authentication, Long id) {
        if (id == null || id <= 0) return false;

        return queries.handle(new GetTripByIdQuery(id))
                .map(resource -> actor.ownsDriver(authentication,
                    resource.getDriverProfileIdValue()))
                .orElse(false);
    }

    public boolean canRead(Authentication auth, Trip trip) {
        return visibility.canRead(auth,
                trip.getDriverProfileIdValue(),
                trip.getPassengers().stream()
                        .map(passenger -> passenger.getStudentIdValue())
                        .toList());
    }

    public boolean canReadById(Authentication auth, Long id) {
        return id != null && id > 0
                && queries.handle(new GetTripByIdQuery(id))
                .filter(trip -> canRead(auth, trip))
                .isPresent();
    }

    public boolean canSeePassenger(Authentication auth, Trip trip, Long studentId) {
        return visibility.ownsDriver(auth, trip.getDriverProfileIdValue())
                || visibility.isTutorOf(auth, studentId);
    }
}
