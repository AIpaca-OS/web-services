package com.aipaca.rumbo.platform.routes.interfaces.acl;

import com.aipaca.rumbo.platform.routes.application.queryservices.RouteQueryService;
import com.aipaca.rumbo.platform.routes.domain.model.queries.GetRouteByIdQuery;
import com.aipaca.rumbo.platform.routes.domain.model.aggregates.Route;
import com.aipaca.rumbo.platform.shared.application.acl.RouteNoticeAudience;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoutesContextFacade implements RouteNoticeAudience {

    private final RouteQueryService routeQueryService;

    public RoutesContextFacade(RouteQueryService routeQueryService) {
        this.routeQueryService = routeQueryService;
    }

    @Override
    public Optional<List<Long>> findStudentIds(
            Long routeId,
            Long driverProfileId) {

        return routeQueryService.handle(
                new GetRouteByIdQuery(routeId))
                .filter(Route::isPublished)
                .filter(route ->
                        driverProfileId.equals(route.getDriverProfileIdValue()))
                .map(route -> route.getAssignments()
                        .stream()
                        .map(assignment -> assignment.getStudentIdValue())
                        .distinct()
                        .toList());
    }
}