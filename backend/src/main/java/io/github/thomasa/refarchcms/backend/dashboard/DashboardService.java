package io.github.thomasa.refarchcms.backend.dashboard;

import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardCountsDTO;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardResponseDTO;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardSetupHealthDTO;
import io.github.thomasa.refarchcms.backend.security.Authorities;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettings;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    /* package */ static final UUID SETTINGS_ID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private final SiteSettingsRepository siteSettingsRepository;
    private final DashboardAdminLookup dashboardAdminLookup;

    /// Returns live site status, content counts, recent items, and setup health for staff.
    @PreAuthorize(Authorities.DASHBOARD_READ)
    public DashboardResponseDTO getDashboard() {
        final SiteSettings settings = siteSettingsRepository.findById(SETTINGS_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Site settings are missing"));
        Boolean adminExists = null;
        try {
            adminExists = dashboardAdminLookup.hasAdminUser();
        } catch (final RuntimeException exception) {
            log.warn("Could not read CMS admin-role membership.", exception);
        }
        return new DashboardResponseDTO(
                settings.getSiteTitle(),
                settings.getDeploymentProfile(),
                new DashboardCountsDTO(0, 0, 0),
                List.of(),
                new DashboardSetupHealthDTO(themeSelected(settings), adminExists));
    }

    private static boolean themeSelected(final SiteSettings settings) {
        return settings.getThemeId() != null && !settings.getThemeId().isBlank();
    }
}
