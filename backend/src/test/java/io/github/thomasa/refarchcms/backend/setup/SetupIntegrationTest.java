package io.github.thomasa.refarchcms.backend.setup;

import static io.github.thomasa.refarchcms.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.thomasa.refarchcms.backend.TestSecurityConfiguration;
import io.github.thomasa.refarchcms.backend.TestUtils;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupRequestDTO;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupStatusResponseDTO;
import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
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
@Import({ TestSecurityConfiguration.class, TestKeycloakAdminConfiguration.class })
class SetupIntegrationTest {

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
        keycloakAdminClient.reset();
        userProfileRepository.deleteAll();
        siteSettingsRepository.findById(SetupService.SETTINGS_ID).ifPresent(settings -> {
            settings.setInstalled(false);
            settings.setSiteTitle(null);
            settings.setLocale(null);
            settings.setDeploymentProfile(null);
            settings.setThemeId(null);
            settings.setInstalledAt(null);
            siteSettingsRepository.save(settings);
        });
    }

    @Test
    void givenUninstalledCms_thenReturnOpenSetupStatus() {
        restTestClient
                .get()
                .uri("/public/setup")
                .exchange()
                .expectStatus().isOk()
                .expectBody(SetupStatusResponseDTO.class)
                .value(status -> {
                    assertThat(status.installed()).isFalse();
                    assertThat(status.themes()).extracting(theme -> theme.id()).containsExactly("starter", "journal");
                });

        assertThat(keycloakAdminClient.calls()).isEmpty();
    }

    @Test
    void givenValidSetupRequest_thenInstallCmsAndLockWizard() {
        final SetupRequestDTO request = new SetupRequestDTO(
                "News Desk", "en", DeploymentProfile.INTERNAL, "setupadmin", "setupadmin@local.cms",
                "setup-pass", "journal");

        restTestClient
                .post()
                .uri("/public/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(SetupStatusResponseDTO.class)
                .value(status -> {
                    assertThat(status.installed()).isTrue();
                    assertThat(status.siteTitle()).isEqualTo("News Desk");
                    assertThat(status.deploymentProfile()).isEqualTo(DeploymentProfile.INTERNAL);
                    assertThat(status.themeId()).isEqualTo("journal");
                });

        assertThat(userProfileRepository.findByKeycloakSubject("setupadmin-setup-subject")).isPresent();
        assertThat(keycloakAdminClient.calls()).containsExactly(
                new RecordingKeycloakAdminClient.Call("setupadmin", "setupadmin@local.cms", "setup-pass"));

        restTestClient
                .post()
                .uri("/public/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isEqualTo(409);

        assertThat(keycloakAdminClient.calls()).hasSize(1);
    }

    @Test
    void givenEncodedSetupPath_thenKeepDecomposedAdminPassword() {
        final String decomposedPassword = "e\u0301setup-pa";
        final SetupRequestDTO request = new SetupRequestDTO(
                "News Desk", "en", DeploymentProfile.PUBLIC, "encodedadmin", "encodedadmin@local.cms",
                decomposedPassword, "starter");

        restTestClient
                .post()
                .uri(URI.create("/public/%73etup"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk();

        assertThat(keycloakAdminClient.calls()).containsExactly(
                new RecordingKeycloakAdminClient.Call(
                        "encodedadmin", "encodedadmin@local.cms", decomposedPassword));
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void givenShortAdminPassword_thenRejectWithoutLoggingPassword(final CapturedOutput output) {
        final SetupRequestDTO request = new SetupRequestDTO(
                "News Desk", "en", DeploymentProfile.PUBLIC, "shortpass", "shortpass@local.cms",
                "leakpw7", "starter");

        restTestClient
                .post()
                .uri("/public/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest();

        assertThat(output.getAll()).doesNotContain("leakpw7");
        assertThat(keycloakAdminClient.calls()).isEmpty();
    }

    @Test
    void givenUnknownTheme_thenRejectSetup() {
        final SetupRequestDTO request = new SetupRequestDTO(
                "News Desk", "en", DeploymentProfile.PUBLIC, "setupadmin", "setupadmin@local.cms",
                "setup-pass", "missing-theme");

        restTestClient
                .post()
                .uri("/public/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isBadRequest();

        restTestClient
                .get()
                .uri("/public/setup")
                .exchange()
                .expectStatus().isOk()
                .expectBody(SetupStatusResponseDTO.class)
                .value(status -> assertThat(status.installed()).isFalse());

        assertThat(keycloakAdminClient.calls()).isEmpty();
    }
}
