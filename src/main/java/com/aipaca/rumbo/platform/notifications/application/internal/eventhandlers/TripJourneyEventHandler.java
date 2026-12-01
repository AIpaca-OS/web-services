package com.aipaca.rumbo.platform.notifications.application.internal.eventhandlers;

import com.aipaca.rumbo.platform.notifications.application.commandservices.NotificationCommandService;
import com.aipaca.rumbo.platform.notifications.domain.model.commands.CreateStudentJourneyNotificationCommand;
import com.aipaca.rumbo.platform.notifications.domain.model.valueobjects.JourneyEvent;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.application.result.Result;
import com.aipaca.rumbo.platform.shared.domain.model.events.TripJourneyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TripJourneyEventHandler {

    private final NotificationCommandService notificationCommandService;
    private final AuthorizedTutors authorizedTutors;

    public TripJourneyEventHandler(
            NotificationCommandService notificationCommandService,
            AuthorizedTutors authorizedTutors) {
        this.notificationCommandService = notificationCommandService;
        this.authorizedTutors = authorizedTutors;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void on(TripJourneyEvent event) {

        var journeyEvent = JourneyEvent.valueOf(event.kind().name());

        String title = switch (event.kind()) {
            case TRIP_PLANNED -> "Viaje programado";
            case TRIP_STARTED -> "Recorrido iniciado";
            case STOP_SERVED -> "Parada atendida";
            case ABSENT -> "Ausencia registrada";
            case STUDENT_ARRIVED -> "Llegada confirmada";
            case TRIP_CANCELLED -> "Viaje cancelado";
            case TRIP_COMPLETED -> "Viaje finalizado";
        };

        for (Long studentId : event.studentIds()) {
            for (Long tutorId : authorizedTutors.findByStudentId(studentId)) {

                var command = new CreateStudentJourneyNotificationCommand(
                        studentId,
                        event.routeId(),
                        event.tripId(),
                        journeyEvent,
                        title,
                        title + " en el viaje del " + event.serviceDate() + ".",
                        tutorId
                );

                var result = notificationCommandService.handle(command);

                if (result instanceof Result.Failure(var error)) {
                    throw new IllegalStateException(error.message());
                }
            }
        }
    }
}