package com.aipaca.rumbo.platform.notifications.application.internal.eventhandlers;

import com.aipaca.rumbo.platform.notifications.application.commandservices.NotificationCommandService;
import com.aipaca.rumbo.platform.notifications.domain.model.commands.CreateStudentJourneyNotificationCommand;
import com.aipaca.rumbo.platform.notifications.domain.model.valueobjects.JourneyEvent;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.application.result.Result;
import com.aipaca.rumbo.platform.shared.domain.model.events.RoutePublishedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoutePublishedEventHandler {

    private final NotificationCommandService notificationCommandService;
    private final AuthorizedTutors authorizedTutors;

    public RoutePublishedEventHandler(
            NotificationCommandService notificationCommandService,
            AuthorizedTutors authorizedTutors) {
        this.notificationCommandService = notificationCommandService;
        this.authorizedTutors = authorizedTutors;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void on(RoutePublishedEvent event) {
        for (Long studentId : event.studentIds()) {
            for (Long tutorId : authorizedTutors.findByStudentId(studentId)) {

                var command = new CreateStudentJourneyNotificationCommand(
                        studentId,
                        event.routeId(),
                        null,
                        JourneyEvent.ROUTE_PUBLISHED,
                        "Ruta publicada",
                        "La ruta " + event.routeName() + " ya esta disponible.",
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