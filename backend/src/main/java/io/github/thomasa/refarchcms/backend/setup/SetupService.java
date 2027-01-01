package io.github.thomasa.refarchcms.backend.setup;

import io.github.thomasa.refarchcms.backend.setup.dto.SetupRequestDTO;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupStatusResponseDTO;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettings;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfile;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SetupService {

    /* package */ static final UUID SETTINGS_ID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private final SiteSettingsRepository siteSettingsRepository;
    private final UserProfileRepository userProfileRepository;
    private final KeycloakAdminClient keycloakAdminClient;

    @Transactional(readOnly = true)
    public SetupStatusResponseDTO getStatus() {
        return toStatus(requireSettings());
    }

    @Transactional
    public SetupStatusResponseDTO complete(final SetupRequestDTO request) {
        final SiteSettings settings = siteSettingsRepository.findLockedById(SETTINGS_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Site settings are missing"));
        if (settings.isInstalled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Setup is already complete");
        }
        if (!StarterThemes.isBundled(request.themeId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown starter theme");
        }

        final String subject = keycloakAdminClient.createAdminUser(
                request.adminUsername(), request.adminEmail(), request.adminPassword());
        final UserProfile profile = userProfileRepository.findByKeycloakSubject(subject).orElseGet(UserProfile::new);
        profile.setKeycloakSubject(subject);
        profile.setUsername(request.adminUsername());
        profile.setEmail(request.adminEmail());
        profile.setDisplayName(request.adminUsername());
        userProfileRepository.save(profile);

        settings.setInstalled(true);
        settings.setSiteTitle(request.siteTitle());
        settings.setLocale(request.locale());
        settings.setDeploymentProfile(request.deploymentProfile());
        settings.setThemeId(request.themeId());
        settings.setInstalledAt(Instant.now());
        return toStatus(siteSettingsRepository.save(settings));
    }

    private SiteSettings requireSettings() {
        return siteSettingsRepository.findById(SETTINGS_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Site settings are missing"));
    }

    private SetupStatusResponseDTO toStatus(final SiteSettings settings) {
        return new SetupStatusResponseDTO(
                settings.isInstalled(),
                settings.getSiteTitle(),
                settings.getLocale(),
                settings.getDeploymentProfile(),
                settings.getThemeId(),
                StarterThemes.bundled());
    }
}
