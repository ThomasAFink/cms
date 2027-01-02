package io.github.thomasa.refarchcms.backend.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/// First-run health shown on the admin dashboard.
public record DashboardSetupHealthDTO(boolean themeSelected, @Schema(nullable = true) Boolean adminExists) {
}
