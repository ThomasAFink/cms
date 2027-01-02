package io.github.thomasa.refarchcms.backend.setup;

import io.github.thomasa.refarchcms.backend.setup.dto.SetupRequestDTO;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupStatusResponseDTO;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettings;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfile;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.time.Instant;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
public class SetupService {

    /* package */ static final UUID SETTINGS_ID = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    private final SiteSettingsRepository siteSettingsRepository;
    private final UserProfileRepository userProfileRepository;
    private final KeycloakAdminClient keycloakAdminClient;
    private final TransactionTemplate cleanupTransaction;

    public SetupService(final SiteSettingsRepository siteSettingsRepository,
            final UserProfileRepository userProfileRepository, final KeycloakAdminClient keycloakAdminClient,
            final PlatformTransactionManager transactionManager) {
        this.siteSettingsRepository = siteSettingsRepository;
        this.userProfileRepository = userProfileRepository;
        this.keycloakAdminClient = keycloakAdminClient;
        this.cleanupTransaction = new TransactionTemplate(transactionManager);
        this.cleanupTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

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
        registerRollbackCleanup(subject);
        try {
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
        } catch (final RuntimeException exception) {
            if (!TransactionSynchronizationManager.isSynchronizationActive()) {
                deleteCreatedAdmin(subject);
            }
            throw exception;
        }
    }

    private void registerRollbackCleanup(final String subject) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(final int status) {
                if (status != STATUS_COMMITTED) {
                    deleteCreatedAdmin(subject);
                }
            }
        });
    }

    private void deleteCreatedAdmin(final String subject) {
        try {
            cleanupTransaction.executeWithoutResult(status -> {
                siteSettingsRepository.findLockedById(SETTINGS_ID);
                if (userProfileRepository.findByKeycloakSubject(subject).isPresent()) {
                    return;
                }
                keycloakAdminClient.deleteAdminUser(subject);
            });
        } catch (final RuntimeException exception) {
            log.warn("Could not delete the incomplete Keycloak setup user {}.", subject, exception);
        }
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
