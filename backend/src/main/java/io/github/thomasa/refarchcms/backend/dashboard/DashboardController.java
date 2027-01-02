package io.github.thomasa.refarchcms.backend.dashboard;

import io.github.thomasa.refarchcms.backend.configuration.OpenAPIDocumentationConfiguration;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardResponseDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/dashboard", produces = MediaType.APPLICATION_JSON_VALUE)
@SecurityRequirement(name = OpenAPIDocumentationConfiguration.SECURITY_SCHEME_NAME)
public class DashboardController {

    private final DashboardService dashboardService;

    /// Returns the staff dashboard with site status, live counts, recent content, and setup health.
    ///
    /// Requires a staff CMS role. Readers are rejected.
    @GetMapping
    public DashboardResponseDTO getDashboard() {
        return dashboardService.getDashboard();
    }
}
