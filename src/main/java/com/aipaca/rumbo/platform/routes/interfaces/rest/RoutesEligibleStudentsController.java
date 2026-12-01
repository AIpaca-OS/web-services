package com.aipaca.rumbo.platform.routes.interfaces.rest;

import com.aipaca.rumbo.platform.shared.application.acl.EligibleStudentCatalog;
import com.aipaca.rumbo.platform.shared.infrastructure.security.JourneyVisibility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("platformRoutesEligibleStudentsController")
@RequestMapping("/api/v1/routes")
@Tag(name = "Routes", description = "School route planning endpoints")
public class RoutesEligibleStudentsController {

    private final EligibleStudentCatalog catalog;
    private final JourneyVisibility visibility;

    public RoutesEligibleStudentsController(
            EligibleStudentCatalog catalog,
            JourneyVisibility visibility) {
        this.catalog = catalog;
        this.visibility = visibility;
    }

    @GetMapping("/eligible-students")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Get students eligible for the authenticated driver")
    public ResponseEntity<List<EligibleStudentCatalog.StudentSummary>>
            getEligibleStudents(Authentication authentication) {

        var driverId = visibility.driverId(authentication)
                .orElseThrow(() ->
                        new AccessDeniedException("Driver profile required"));

        return ResponseEntity.ok(catalog.findByDriverId(driverId));
    }
}