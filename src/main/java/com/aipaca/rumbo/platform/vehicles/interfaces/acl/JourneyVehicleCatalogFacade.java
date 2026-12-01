package com.aipaca.rumbo.platform.vehicles.interfaces.acl;

import com.aipaca.rumbo.platform.shared.application.acl.JourneyVehicleCatalog;
import com.aipaca.rumbo.platform.vehicles.application.queryservices.VehicleQueryService;
import com.aipaca.rumbo.platform.vehicles.domain.model.queries.GetVehicleByIdQuery;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class JourneyVehicleCatalogFacade implements JourneyVehicleCatalog {

    private final VehicleQueryService vehicles;

    public JourneyVehicleCatalogFacade(VehicleQueryService vehicles) {
        this.vehicles = vehicles;
    }

    @Override
    public Optional<Integer> capacityForDriver(Long vehicleId, Long driverId) {
        if (vehicleId == null || driverId == null) return Optional.empty();

        return vehicles.handle(new GetVehicleByIdQuery(vehicleId))
                .filter(vehicle -> driverId.equals(vehicle.getDriverProfileIdValue()))
                .map(vehicle -> vehicle.getCapacity());
    }
}