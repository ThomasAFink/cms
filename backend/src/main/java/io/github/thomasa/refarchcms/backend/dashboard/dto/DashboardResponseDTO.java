package io.github.thomasa.refarchcms.backend.dashboard.dto;

import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/// Staff dashboard payload for the admin home screen.
public record DashboardResponseDTO(
        @Schema(nullable = true) String siteTitle,
        @Schema(nullable = true) DeploymentProfile deploymentProfile,
        DashboardCountsDTO counts,
        List<DashboardRecentItemDTO> recentContent,
        DashboardSetupHealthDTO setupHealth) {

    public DashboardResponseDTO {
        recentContent = List.copyOf(recentContent);
    }
}
