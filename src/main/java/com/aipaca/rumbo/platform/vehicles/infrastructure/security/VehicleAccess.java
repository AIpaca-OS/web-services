package com.aipaca.rumbo.platform.vehicles.infrastructure.security;

import com.aipaca.rumbo.platform.vehicles.application.queryservices.VehicleQueryService;
import com.aipaca.rumbo.platform.vehicles.domain.model.queries.GetVehicleByIdQuery;
import com.aipaca.rumbo.platform.shared.infrastructure.security.RumboActor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class VehicleAccess {

    private final VehicleQueryService queries;
    private final RumboActor actor;

    public VehicleAccess(VehicleQueryService queries, RumboActor actor) {
        this.queries = queries;
        this.actor = actor;
    }

    public boolean isOwner(Authentication authentication, Long id) {
        if (id == null || id <= 0) return false;

        return queries.handle(new GetVehicleByIdQuery(id))
                .map(resource -> actor.ownsDriver(authentication,
                    resource.getDriverProfileIdValue()))
                .orElse(false);
    }
}
