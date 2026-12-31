package io.github.thomasa.refarchcms.backend.userprofile;

import static io.github.thomasa.refarchcms.backend.TestConstants.SPRING_TEST_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.thomasa.refarchcms.backend.TestSecurityConfiguration;
import io.github.thomasa.refarchcms.backend.TestUtils;
import io.github.thomasa.refarchcms.backend.userprofile.dto.UserProfileResponseDTO;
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
class UserProfileIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Container
    @ServiceConnection
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    @Autowired
    private UserProfileRepository userProfileRepository;

    @BeforeEach
    void setUp() {
        userProfileRepository.deleteAll();
    }

    @ParameterizedTest
    @ValueSource(strings = { "admin", "editor", "author", "contributor", "reader" })
    void givenCmsRole_thenReturnPersistedProfile(final String role) {
        restTestClient
                .get()
                .uri("/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + role)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(UserProfileResponseDTO.class)
                .value(profile -> {
                    assertThat(profile.subject()).isEqualTo(role + "-subject");
                    assertThat(profile.username()).isEqualTo(role);
                    assertThat(profile.roles()).containsExactly(role);
                });

        assertThat(userProfileRepository.findByKeycloakSubject(role + "-subject")).isPresent();
    }

    @Test
    void givenAuthenticatedTheEntityRequest_thenPersistProfileFromFilter() {
        restTestClient
                .get()
                .uri("/theEntity")
                .header(HttpHeaders.AUTHORIZATION, "Bearer reader")
                .exchange()
                .expectStatus().isOk();

        assertThat(userProfileRepository.findByKeycloakSubject("reader-subject")).isPresent();
    }

    @Test
    void givenLongFederatedSubject_thenPersistProfile() {
        restTestClient
                .get()
                .uri("/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + TestSecurityConfiguration.LONG_SUBJECT_TOKEN)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserProfileResponseDTO.class)
                .value(profile -> assertThat(profile.subject()).isEqualTo(TestSecurityConfiguration.LONG_SUBJECT));

        assertThat(userProfileRepository.findByKeycloakSubject(TestSecurityConfiguration.LONG_SUBJECT)).isPresent();
    }

    @ParameterizedTest
    @ValueSource(strings = { "admin", "editor", "author", "contributor" })
    void givenStaffRole_thenAllowStaffProfile(final String role) {
        restTestClient
                .get()
                .uri("/profile/staff")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + role)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void givenReaderRole_thenRejectStaffProfile() {
        restTestClient
                .get()
                .uri("/profile/staff")
                .header(HttpHeaders.AUTHORIZATION, "Bearer reader")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void givenNoAuthentication_thenRejectProfile() {
        restTestClient
                .get()
                .uri("/profile")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
