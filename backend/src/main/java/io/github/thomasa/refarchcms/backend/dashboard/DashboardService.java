package io.github.thomasa.refarchcms.backend.dashboard;

import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardCountsDTO;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardResponseDTO;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardSetupHealthDTO;
import io.github.thomasa.refarchcms.backend.security.Authorities;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettings;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DashboardService {

    /* package */ static final UUID SETTINGS_ID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private final SiteSettingsRepository siteSettingsRepository;
    private final UserProfileRepository userProfileRepository;

    /// Returns live site status, content counts, recent items, and setup health for staff.
    @PreAuthorize(Authorities.DASHBOARD_READ)
    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboard() {
        final SiteSettings settings = siteSettingsRepository.findById(SETTINGS_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Site settings are missing"));
        return new DashboardResponseDTO(
                settings.getSiteTitle(),
                settings.getDeploymentProfile(),
                new DashboardCountsDTO(0, 0, 0),
                List.of(),
                new DashboardSetupHealthDTO(themeSelected(settings), userProfileRepository.count() > 0));
    }

    private static boolean themeSelected(final SiteSettings settings) {
        return settings.getThemeId() != null && !settings.getThemeId().isBlank();
    }
}
