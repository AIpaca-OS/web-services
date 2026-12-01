package com.aipaca.rumbo.platform.trips.interfaces.acl;

import com.aipaca.rumbo.platform.shared.application.acl.IncidentTripAudience;
import com.aipaca.rumbo.platform.trips.application.queryservices.TripQueryService;
import com.aipaca.rumbo.platform.trips.domain.model.queries.GetTripByIdQuery;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class IncidentTripAudienceFacade
        implements IncidentTripAudience {

    private final TripQueryService trips;

    public IncidentTripAudienceFacade(TripQueryService trips) {
        this.trips = trips;
    }

    @Override
    public Optional<TripScope> findByTripId(Long tripId) {
        if (tripId == null || tripId <= 0) {
            return Optional.empty();
        }

        return trips.handle(new GetTripByIdQuery(tripId))
                .map(trip -> new TripScope(
                        trip.getDriverProfileIdValue(),
                        trip.getPassengers().stream()
                                .map(passenger -> passenger.getStudentIdValue())
                                .toList()));
    }
}