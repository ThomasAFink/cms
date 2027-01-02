package io.github.thomasa.refarchcms.backend.dashboard;

import static io.github.thomasa.refarchcms.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.thomasa.refarchcms.backend.TestSecurityConfiguration;
import io.github.thomasa.refarchcms.backend.TestUtils;
import io.github.thomasa.refarchcms.backend.dashboard.dto.DashboardResponseDTO;
import io.github.thomasa.refarchcms.backend.setup.RecordingKeycloakAdminClient;
import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettings;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfile;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles(profiles = { SPRING_TEST_PROFILE })
@Import(TestSecurityConfiguration.class)
class DashboardIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private SiteSettingsRepository siteSettingsRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private RecordingKeycloakAdminClient keycloakAdminClient;

    @Container
    @ServiceConnection
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    @BeforeEach
    void setUp() {
        userProfileRepository.deleteAll();
        final SiteSettings settings = siteSettingsRepository.findById(DashboardService.SETTINGS_ID).orElseThrow();
        settings.setInstalled(true);
        settings.setSiteTitle("News Desk");
        settings.setLocale("en");
        settings.setDeploymentProfile(DeploymentProfile.INTERNAL);
        settings.setThemeId("journal");
        settings.setInstalledAt(Instant.parse("2026-12-01T00:00:00Z"));
        siteSettingsRepository.save(settings);

        final UserProfile admin = new UserProfile();
        admin.setKeycloakSubject("setup-admin-subject");
        admin.setUsername("setupadmin");
        admin.setEmail("setupadmin@local.cms");
        admin.setDisplayName("setupadmin");
        userProfileRepository.save(admin);
        keycloakAdminClient.reset();
        keycloakAdminClient.setAdminExists(true);
    }

    @ParameterizedTest
    @ValueSource(strings = { "admin", "editor", "author", "contributor" })
    void givenStaffRole_thenReturnLiveDashboard(final String role) {
        restTestClient
                .get()
                .uri("/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + role)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(DashboardResponseDTO.class)
                .value(dashboard -> {
                    assertThat(dashboard.siteTitle()).isEqualTo("News Desk");
                    assertThat(dashboard.deploymentProfile()).isEqualTo(DeploymentProfile.INTERNAL);
                    assertThat(dashboard.counts().pages()).isZero();
                    assertThat(dashboard.counts().posts()).isZero();
                    assertThat(dashboard.counts().pendingComments()).isZero();
                    assertThat(dashboard.recentContent()).isEmpty();
                    assertThat(dashboard.setupHealth().themeSelected()).isTrue();
                    assertThat(dashboard.setupHealth().adminExists()).isTrue();
                });
    }

    @Test
    void givenReaderRole_thenRejectDashboard() {
        restTestClient
                .get()
                .uri("/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer reader")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void givenNoAuthentication_thenRejectDashboard() {
        restTestClient
                .get()
                .uri("/dashboard")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void givenMissingTheme_thenReportIncompleteSetupHealth() {
        final SiteSettings settings = siteSettingsRepository.findById(DashboardService.SETTINGS_ID).orElseThrow();
        settings.setThemeId(null);
        siteSettingsRepository.save(settings);
        userProfileRepository.deleteAll();

        restTestClient
                .get()
                .uri("/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer editor")
                .exchange()
                .expectStatus().isOk()
                .expectBody(DashboardResponseDTO.class)
                .value(dashboard -> {
                    assertThat(dashboard.setupHealth().themeSelected()).isFalse();
                    assertThat(dashboard.setupHealth().adminExists()).isTrue();
                });
    }

    @Test
    void givenEditorProfileWithoutAdminRole_thenReportMissingAdmin() {
        userProfileRepository.deleteAll();
        keycloakAdminClient.setAdminExists(false);

        restTestClient
                .get()
                .uri("/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer editor")
                .exchange()
                .expectStatus().isOk()
                .expectBody(DashboardResponseDTO.class)
                .value(dashboard -> assertThat(dashboard.setupHealth().adminExists()).isFalse());

        assertThat(userProfileRepository.findByKeycloakSubject("editor-subject")).isPresent();
    }

    @Test
    void givenAdminLookupFailure_thenKeepDashboardAndUnknownAdmin() {
        keycloakAdminClient.setFailAdminLookup(true);

        restTestClient
                .get()
                .uri("/dashboard")
                .header(HttpHeaders.AUTHORIZATION, "Bearer editor")
                .exchange()
                .expectStatus().isOk()
                .expectBody(DashboardResponseDTO.class)
                .value(dashboard -> {
                    assertThat(dashboard.siteTitle()).isEqualTo("News Desk");
                    assertThat(dashboard.setupHealth().themeSelected()).isTrue();
                    assertThat(dashboard.setupHealth().adminExists()).isNull();
                });
    }
}
