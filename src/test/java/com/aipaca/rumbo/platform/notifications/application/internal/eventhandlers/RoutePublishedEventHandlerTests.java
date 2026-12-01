package com.aipaca.rumbo.platform.notifications.application.internal.eventhandlers;

import com.aipaca.rumbo.platform.notifications.application.commandservices.NotificationCommandService;
import com.aipaca.rumbo.platform.notifications.domain.model.commands.CreateStudentJourneyNotificationCommand;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.application.result.Result;
import com.aipaca.rumbo.platform.shared.domain.model.events.RoutePublishedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class RoutePublishedEventHandlerTests {

    @Test
    void notifiesEachAuthorizedTutor() {

        var commands = mock(NotificationCommandService.class);
        var tutors = mock(AuthorizedTutors.class);

        when(tutors.findByStudentId(2L))
                .thenReturn(List.of(1L, 3L));

        when(commands.handle(any(CreateStudentJourneyNotificationCommand.class)))
                .thenReturn(Result.success(1L));

        var handler = new RoutePublishedEventHandler(commands, tutors);

        handler.on(new RoutePublishedEvent(
                5L, "Ruta de prueba", List.of(2L)));

        verify(commands).handle(argThat(
                (CreateStudentJourneyNotificationCommand command) ->
                        Long.valueOf(1L).equals(command.recipientProfileId())
                        && Long.valueOf(2L).equals(command.studentId())));

        verify(commands).handle(argThat(
                (CreateStudentJourneyNotificationCommand command) ->
                        Long.valueOf(3L).equals(command.recipientProfileId())));
    }

    @Test
    void doesNotNotifyUnauthorizedTutors() {

        var commands = mock(NotificationCommandService.class);
        var tutors = mock(AuthorizedTutors.class);

        when(tutors.findByStudentId(2L))
                .thenReturn(List.of());

        var handler = new RoutePublishedEventHandler(commands, tutors);

        handler.on(new RoutePublishedEvent(
                5L, "Ruta de prueba", List.of(2L)));

        verifyNoInteractions(commands);
    }
}