package com.aipaca.rumbo.platform.shared.application.acl;

import java.util.List;
import java.util.Optional;

public interface RouteNoticeAudience {

    Optional<List<Long>> findStudentIds(
            Long routeId,
            Long driverProfileId);
}