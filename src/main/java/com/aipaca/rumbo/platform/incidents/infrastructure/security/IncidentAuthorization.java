package com.aipaca.rumbo.platform.incidents.infrastructure.security;

import com.aipaca.rumbo.platform.incidents.application.queryservices.IncidentQueryService;
import com.aipaca.rumbo.platform.incidents.application.queryservices.DelayQueryService;
import com.aipaca.rumbo.platform.incidents.domain.model.queries.GetIncidentByIdQuery;
import com.aipaca.rumbo.platform.incidents.domain.model.queries.GetDelayByIdQuery;
import com.aipaca.rumbo.platform.incidents.domain.model.aggregates.Incident;
import com.aipaca.rumbo.platform.shared.application.acl.IncidentTripAudience;
import com.aipaca.rumbo.platform.shared.infrastructure.security.JourneyVisibility;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class IncidentAuthorization {

    private final IncidentTripAudience trips;
    private final JourneyVisibility visibility;
    private final IncidentQueryService incidents;
    private final DelayQueryService delays;

    public IncidentAuthorization(
            IncidentTripAudience trips,
            JourneyVisibility visibility,
            IncidentQueryService incidents,
            DelayQueryService delays) {
        this.trips = trips;
        this.visibility = visibility;
        this.incidents = incidents;
        this.delays = delays;
    }

    public boolean ownsTrip(Authentication auth, Long tripId) {
        return trips.findByTripId(tripId)
                .filter(trip -> visibility.ownsDriver(auth, trip.driverId()))
                .isPresent();
    }

    public boolean canReadTrip(Authentication auth, Long tripId) {
        return trips.findByTripId(tripId)
                .filter(trip -> visibility.canRead(
                        auth, trip.driverId(), trip.studentIds()))
                .isPresent();
    }

    public boolean canReport(
            Authentication auth, Long tripId,
            Long reporterId, Long studentId) {
        return visibility.ownsDriver(auth, reporterId)
                && trips.findByTripId(tripId)
                .filter(trip -> reporterId.equals(trip.driverId()))
                .filter(trip -> studentId == null
                        || trip.studentIds().contains(studentId))
                .isPresent();
    }

    public boolean canReadIncident(
            Authentication auth, Incident incident) {
        return ownsTrip(auth, incident.getTripIdValue())
                || (canReadTrip(auth, incident.getTripIdValue())
                && (incident.getStudentIdValue() == null
                || visibility.isTutorOf(auth, incident.getStudentIdValue())));
    }

    public boolean canReadIncidentById(
            Authentication auth, Long incidentId) {
        return incidents.handle(new GetIncidentByIdQuery(incidentId))
                .filter(incident -> canReadIncident(auth, incident))
                .isPresent();
    }

    public boolean ownsIncident(Authentication auth, Long incidentId) {
        return incidents.handle(new GetIncidentByIdQuery(incidentId))
                .filter(incident -> ownsTrip(auth, incident.getTripIdValue()))
                .isPresent();
    }

    public boolean canAcknowledge(
            Authentication auth, Long incidentId, Long tutorId) {
        return visibility.tutorId(auth).filter(tutorId::equals).isPresent()
                && canReadIncidentById(auth, incidentId);
    }

    public boolean canReadDelay(Authentication auth, Long delayId) {
        return delays.handle(new GetDelayByIdQuery(delayId))
                .filter(delay -> canReadTrip(auth, delay.getTripIdValue()))
                .isPresent();
    }

    public boolean canUpdateDelay(
            Authentication auth, Long delayId, Long reporterId) {
        return delays.handle(new GetDelayByIdQuery(delayId))
                .filter(delay -> canReport(
                        auth, delay.getTripIdValue(), reporterId, null))
                .isPresent();
    }
}