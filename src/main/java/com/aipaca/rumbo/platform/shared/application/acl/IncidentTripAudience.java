package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.List;
import java.util.Optional;

public interface IncidentTripAudience {

    record TripScope(Long driverId, List<Long> studentIds) {
        public TripScope {
            studentIds = List.copyOf(studentIds);
        }
    }

    Optional<TripScope> findByTripId(Long tripId);
}