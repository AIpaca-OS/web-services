package com.aipaca.rumbo.platform.notifications.application.internal.commandservices;

import com.aipaca.rumbo.platform.notifications.domain.model.aggregates.Notification;
import com.aipaca.rumbo.platform.notifications.domain.model.commands.CreateNotificationCommand;
import com.aipaca.rumbo.platform.notifications.domain.repositories.NotificationRepository;
import com.aipaca.rumbo.platform.shared.application.acl.AccountIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.DriverIdentity;
import com.aipaca.rumbo.platform.shared.application.acl.AuthorizedTutors;
import com.aipaca.rumbo.platform.shared.application.acl.RouteNoticeAudience;
import com.aipaca.rumbo.platform.shared.application.result.ApplicationError;
import com.aipaca.rumbo.platform.shared.application.result.Result;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
@Transactional
public class RouteNoticeCommandService {

    private final NotificationRepository notificationRepository;
    private final AccountIdentity accountIdentity;
    private final DriverIdentity driverIdentity;
    private final AuthorizedTutors authorizedTutors;
    private final RouteNoticeAudience routeNoticeAudience;

    public RouteNoticeCommandService(
            NotificationRepository notificationRepository,
            AccountIdentity accountIdentity,
            DriverIdentity driverIdentity,
            AuthorizedTutors authorizedTutors,
            RouteNoticeAudience routeNoticeAudience) {

        this.notificationRepository = notificationRepository;
        this.accountIdentity = accountIdentity;
        this.driverIdentity = driverIdentity;
        this.authorizedTutors = authorizedTutors;
        this.routeNoticeAudience = routeNoticeAudience;
    }

    public Result<Long, ApplicationError> handle(
            CreateNotificationCommand command,
            String username) {

        var driverId = accountIdentity.findIdByUsername(username)
                .flatMap(driverIdentity::findDriverProfileId)
                .orElseThrow(() ->
                        new AccessDeniedException("Driver profile required"));

        var students = routeNoticeAudience.findStudentIds(
                command.routeId(), driverId)
                .orElseThrow(() ->
                        new AccessDeniedException("Published route not owned by driver"));

        var recipients = new HashSet<Long>();

        for (Long studentId : students) {
            recipients.addAll(
                    authorizedTutors.findByStudentId(studentId));
        }

        if (recipients.isEmpty()) {
            return Result.failure(
                    ApplicationError.businessRuleViolation(
                            "Route notice",
                            "No authorized tutors found"));
        }

        recipients.remove(driverId);

        var driverCopy = saveFor(command, driverId);

        for (Long tutorId : recipients) {
            saveFor(command, tutorId);
        }

        return Result.success(driverCopy.getId());
    }

    private Notification saveFor(
            CreateNotificationCommand command,
            Long recipientId) {

        var addressedCommand = new CreateNotificationCommand(
                command.type(),
                command.priority(),
                command.title(),
                command.message(),
                command.routeId(),
                null,
                recipientId
        );

        return notificationRepository.save(
                new Notification(addressedCommand));
    }
}