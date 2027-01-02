package io.github.thomasa.refarchcms.backend.dashboard.dto;

/// First-run health shown on the admin dashboard.
public record DashboardSetupHealthDTO(boolean themeSelected, boolean adminExists) {
}
