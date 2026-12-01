package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.Optional;

public interface JourneyVehicleCatalog {
    Optional<Integer> capacityForDriver(Long vehicleId, Long driverId);
}