package io.github.thomasa.refarchcms.backend.dashboard.dto;

import java.util.UUID;

/// Recent page or post shown on the admin dashboard.
public record DashboardRecentItemDTO(UUID id, String type, String title) {
}
