package com.aipaca.rumbo.platform.shared.domain.model.events;

import java.time.LocalDate;
import java.util.List;

/**
 * Integration event describing a student journey transition.
 */
public record TripJourneyEvent(
        Long tripId,
        Long routeId,
        LocalDate serviceDate,
        Kind kind,
        List<Long> studentIds
) {
    public TripJourneyEvent {
        studentIds = List.copyOf(studentIds);
    }

    public enum Kind {
        TRIP_PLANNED,
        TRIP_STARTED,
        STOP_SERVED,
        ABSENT,
        STUDENT_ARRIVED,
        TRIP_CANCELLED,
        TRIP_COMPLETED
    }
}