package io.github.thomasa.refarchcms.backend.dashboard.dto;

/// Live editorial counts for the admin dashboard. Pages, posts, and comments stay at zero until
/// those modules store content.
public record DashboardCountsDTO(long pages, long posts, long pendingComments) {
}
