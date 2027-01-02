package io.github.thomasa.refarchcms.backend.setup.dto;

import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SetupRequestDTO(
        @NotBlank @Size(min = 1, max = 255) String siteTitle,
        @NotBlank @Size(min = 1, max = 16) String locale,
        @NotNull DeploymentProfile deploymentProfile,
        @NotBlank @Size(min = 3, max = 255) String adminUsername,
        @NotBlank @Email @Size(max = 255) String adminEmail,
        @NotBlank @Size(min = 8, max = 255) String adminPassword,
        @NotBlank String themeId) {
}
