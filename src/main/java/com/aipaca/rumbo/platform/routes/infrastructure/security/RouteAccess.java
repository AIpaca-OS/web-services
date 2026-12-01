package com.aipaca.rumbo.platform.routes.infrastructure.security;

import com.aipaca.rumbo.platform.routes.application.queryservices.RouteQueryService;
import com.aipaca.rumbo.platform.routes.domain.model.aggregates.Route;
import com.aipaca.rumbo.platform.routes.domain.model.queries.GetRouteByIdQuery;
import com.aipaca.rumbo.platform.shared.application.acl.EligibleStudentCatalog;
import com.aipaca.rumbo.platform.shared.application.acl.JourneyVehicleCatalog;
import com.aipaca.rumbo.platform.shared.infrastructure.security.JourneyVisibility;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;

@Component
public class RouteAccess {

    private final RouteQueryService queries;
    private final JourneyVisibility visibility;
    private final EligibleStudentCatalog students;
    private final JourneyVehicleCatalog vehicles;

    public RouteAccess(RouteQueryService queries,
                       JourneyVisibility visibility,
                       EligibleStudentCatalog students,
                       JourneyVehicleCatalog vehicles) {
        this.queries = queries;
        this.visibility = visibility;
        this.students = students;
        this.vehicles = vehicles;
    }

    public boolean isOwner(Authentication auth, Long id) {
        return id != null && id > 0
                && queries.handle(new GetRouteByIdQuery(id))
                .filter(route -> visibility.ownsDriver(
                        auth, route.getDriverProfileIdValue()))
                .isPresent();
    }

    public boolean canRead(Authentication auth, Route route) {
        if (visibility.ownsDriver(auth, route.getDriverProfileIdValue())) {
            return true;
        }

        return route.isPublished()
                && route.getAssignments().stream()
                .anyMatch(assignment -> visibility.isTutorOf(
                        auth, assignment.getStudentIdValue()));
    }

    public boolean canReadById(Authentication auth, Long id) {
        return id != null && id > 0
                && queries.handle(new GetRouteByIdQuery(id))
                .filter(route -> canRead(auth, route))
                .isPresent();
    }

    public boolean isDriverOwner(Authentication auth, Route route) {
        return visibility.ownsDriver(auth, route.getDriverProfileIdValue());
    }

    public boolean canSeeStudent(Authentication auth, Route route, Long studentId) {
        return isDriverOwner(auth, route)
                || visibility.isTutorOf(auth, studentId);
    }

    public boolean canUseVehicle(Authentication auth, Long vehicleId) {
        return visibility.driverId(auth)
                .filter(driverId -> vehicleId == null
                        || vehicles.capacityForDriver(vehicleId, driverId).isPresent())
                .isPresent();
    }

    public boolean canReplaceAssignments(Authentication auth, Long routeId,
                                         List<Long> studentIds) {
        if (!isOwner(auth, routeId)) return false;

        return queries.handle(new GetRouteByIdQuery(routeId))
                .filter(route -> validStudents(route, studentIds))
                .isPresent();
    }

    public boolean canAssignStudent(Authentication auth, Long routeId, Long studentId) {
        if (!isOwner(auth, routeId) || studentId == null) return false;

        return queries.handle(new GetRouteByIdQuery(routeId))
                .filter(route -> {
                    var ids = new HashSet<Long>();

                    route.getAssignments().forEach(
                            assignment -> ids.add(assignment.getStudentIdValue()));

                    ids.add(studentId);

                    return validStudents(route, List.copyOf(ids));
                }).isPresent();
    }

    public boolean canPublish(Authentication auth, Long routeId) {
        if (!isOwner(auth, routeId)) return false;

        return queries.handle(new GetRouteByIdQuery(routeId))
                .filter(route -> route.getVehicleIdValue() != null)
                .filter(route -> validStudents(route,
                        route.getAssignments().stream()
                                .map(assignment -> assignment.getStudentIdValue())
                                .toList()))
                .isPresent();
    }

    private boolean validStudents(Route route, List<Long> studentIds) {
        if (studentIds == null || studentIds.contains(null)) return false;

        var driverId = route.getDriverProfileIdValue();

        var eligible = students.findByDriverId(driverId).stream()
                .map(EligibleStudentCatalog.StudentSummary::id)
                .toList();

        if (!eligible.containsAll(studentIds)) return false;

        if (route.getVehicleIdValue() == null) return true;

        return vehicles.capacityForDriver(route.getVehicleIdValue(), driverId)
                .filter(capacity -> new HashSet<>(studentIds).size() <= capacity)
                .isPresent();
    }
}