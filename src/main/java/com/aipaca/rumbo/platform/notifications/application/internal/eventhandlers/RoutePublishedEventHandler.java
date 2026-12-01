package com.aipaca.rumbo.platform.notifications.application.internal.eventhandlers;

import com.aipaca.rumbo.platform.notifications.application.commandservices.NotificationCommandService;
import com.aipaca.rumbo.platform.notifications.domain.model.commands.CreateStudentJourneyNotificationCommand;
import com.aipaca.rumbo.platform.notifications.domain.model.valueobjects.JourneyEvent;
import com.aipaca.rumbo.platform.shared.application.result.Result;
import com.aipaca.rumbo.platform.shared.domain.model.events.RoutePublishedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles route publication events and creates student journey notifications.
 */
@Service
public class RoutePublishedEventHandler {

    private final NotificationCommandService notificationCommandService;

    public RoutePublishedEventHandler(
            NotificationCommandService notificationCommandService) {
        this.notificationCommandService = notificationCommandService;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void on(RoutePublishedEvent event) {
        for (Long studentId : event.studentIds()) {

            var command = new CreateStudentJourneyNotificationCommand(
                    studentId,
                    event.routeId(),
                    null,
                    JourneyEvent.ROUTE_PUBLISHED,
                    "Ruta publicada",
                    "La ruta " + event.routeName() + " ya esta disponible.",
                    null
            );

            var result = notificationCommandService.handle(command);

            if (result instanceof Result.Failure(var error)) {
                throw new IllegalStateException(error.message());
            }
        }
    }
}