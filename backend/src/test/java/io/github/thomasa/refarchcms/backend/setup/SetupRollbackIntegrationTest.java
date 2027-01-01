package io.github.thomasa.refarchcms.backend.setup;

import static io.github.thomasa.refarchcms.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.thomasa.refarchcms.backend.TestSecurityConfiguration;
import io.github.thomasa.refarchcms.backend.TestUtils;
import io.github.thomasa.refarchcms.backend.setup.dto.SetupRequestDTO;
import io.github.thomasa.refarchcms.backend.sitesettings.DeploymentProfile;
import io.github.thomasa.refarchcms.backend.sitesettings.SiteSettingsRepository;
import io.github.thomasa.refarchcms.backend.userprofile.UserProfileRepository;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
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
@Import(
    { TestSecurityConfiguration.class, TestKeycloakAdminConfiguration.class,
            SetupRollbackIntegrationTest.FailingProfileConfiguration.class }
)
class SetupRollbackIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private SiteSettingsRepository siteSettingsRepository;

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
    void givenProfileSaveFailure_thenDeleteCreatedKeycloakUser() {
        final SetupRequestDTO request = new SetupRequestDTO(
                "News Desk", "en", DeploymentProfile.PUBLIC, "setupadmin", "setupadmin@local.cms",
                "setup-pass", "starter");

        restTestClient
                .post()
                .uri("/public/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().is5xxServerError();

        assertThat(siteSettingsRepository.findById(SetupService.SETTINGS_ID))
                .get()
                .extracting(settings -> settings.isInstalled())
                .isEqualTo(false);
        assertThat(keycloakAdminClient.deletedSubjects()).containsExactly("setupadmin-setup-subject");
    }

    @TestConfiguration
    static class FailingProfileConfiguration {

        @Bean
        BeanPostProcessor failingUserProfileSave() {
            return new BeanPostProcessor() {
                @Override
                public Object postProcessAfterInitialization(final Object bean, final String beanName) {
                    if (bean instanceof UserProfileRepository repository) {
                        return Proxy.newProxyInstance(
                                UserProfileRepository.class.getClassLoader(),
                                new Class<?>[] { UserProfileRepository.class },
                                (proxy, method, args) -> {
                                    if ("save".equals(method.getName())) {
                                        throw new DataIntegrityViolationException("profile save failed");
                                    }
                                    try {
                                        return method.invoke(repository, args);
                                    } catch (final InvocationTargetException exception) {
                                        throw exception.getCause();
                                    }
                                });
                    }
                    return bean;
                }
            };
        }
    }
}
