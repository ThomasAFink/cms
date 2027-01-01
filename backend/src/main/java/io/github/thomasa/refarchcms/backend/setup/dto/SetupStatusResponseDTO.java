package io.github.thomasa.refarchcms.backend.setup.dto;

import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import java.util.List;

public record SetupStatusResponseDTO(
        boolean installed,
        String siteTitle,
        String locale,
        DeploymentProfile deploymentProfile,
        String themeId,
        List<StarterThemeResponseDTO> themes) {

    public SetupStatusResponseDTO {
        themes = List.copyOf(themes);
    }
}
