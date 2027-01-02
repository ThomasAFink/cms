package io.github.thomasa.refarchcms.backend;

import io.github.thomasa.refarchcms.backend.configuration.security.SecurityProperties;
import io.github.thomasa.refarchcms.backend.setup.TestKeycloakAdminConfiguration;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/// Configures a mocked [JwtDecoder] as Spring bean to test authorization via roles.
///
/// When an Authorization header is provided in the request, the Bearer value is mapped to an
/// equivalent role if registered in [TestSecurityConfiguration#MOCKED_ROLES].
///
/// e.g. `Authorization: "Bearer reader"` -> Role reader
@TestConfiguration
@Import(TestKeycloakAdminConfiguration.class)
@RequiredArgsConstructor
public class TestSecurityConfiguration {

    private final SecurityProperties securityProperties;

    private static final List<String> MOCKED_ROLES = List.of("admin", "editor", "author", "contributor", "reader");
    public static final String LONG_SUBJECT_TOKEN = "admin-long-subject";
    public static final String LONG_SUBJECT = "f:e9aef1fd-56ea-4671-bbd9-03e6063e8b59:very-long-ldap-username-for-cms-profile";

    @Bean
    public JwtDecoder mockedJwtDecoder() {
        JwtDecoder mockedJwtDecoder = Mockito.mock(JwtDecoder.class);

        MOCKED_ROLES.forEach(role -> {
            Mockito.when(mockedJwtDecoder.decode(role))
                    .thenReturn(jwtWithRole(role, role + "-subject"));
        });
        Mockito.when(mockedJwtDecoder.decode(LONG_SUBJECT_TOKEN))
                .thenReturn(jwtWithRole("admin", LONG_SUBJECT));

        return mockedJwtDecoder;
    }

    private Jwt jwtWithRole(String role, String subject) {
        return Jwt.withTokenValue(role)
                .header("alg", "none")
                .subject(subject)
                .claim("preferred_username", role)
                .claim("email", role + "@example.com")
                .claim("name", "Local " + role)
                .claim(
                        "resource_access",
                        Map.of(
                                securityProperties.getClientId(),
                                Map.of("roles", List.of(role))))
                .build();
    }

}
