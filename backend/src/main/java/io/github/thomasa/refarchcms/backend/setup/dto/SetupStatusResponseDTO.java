package io.github.thomasa.refarchcms.backend.setup.dto;

import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record SetupStatusResponseDTO(
        boolean installed,
        @Schema(nullable = true) String siteTitle,
        @Schema(nullable = true) String locale,
        @Schema(nullable = true) DeploymentProfile deploymentProfile,
        @Schema(nullable = true) String themeId,
        List<StarterThemeResponseDTO> themes) {

    public SetupStatusResponseDTO {
        themes = List.copyOf(themes);
    }
}
