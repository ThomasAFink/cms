package io.github.thomasa.refarchcms.backend.configuration.security;

import io.github.thomasa.refarchcms.backend.userprofile.UserProfileSyncFilter;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/// The central class for configuration of all security aspects. Configures all endpoints to require
/// authentication via access token. (except the Spring Boot Actuator endpoints) Additionally it
/// configures the use of role-based authorization (via application.yml) or
/// [KeycloakPermissionsAuthoritiesConverter] (when profile "keycloak-permissions" is set).
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Import(RestClientAutoConfiguration.class)
@Slf4j
public class SecurityConfiguration {
    private final Optional<KeycloakPermissionsAuthoritiesConverter> keycloakPermissionsAuthoritiesConverter;
    private final UserProfileSyncFilter userProfileSyncFilter;

    @Bean
    public FilterRegistrationBean<UserProfileSyncFilter> userProfileSyncFilterRegistration(final UserProfileSyncFilter filter) {
        final FilterRegistrationBean<UserProfileSyncFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain filterChain(final HttpSecurity http) throws Exception {
        // The gateway is the browser session and CSRF boundary. Unauthenticated first-run
        // writes have no JWT, so this resource server skips CSRF on the setup endpoints.
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/public/setup", "/api/public/setup"));
        http
                .authorizeHttpRequests((requests) -> requests.requestMatchers(
                        // allow access to /actuator/info
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/info"),
                        // allow access to /actuator/health for OpenShift Health Check
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/health"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.HEAD, "/actuator/health"),
                        // allow access to /actuator/health/liveness for OpenShift Liveness Check
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/health/liveness"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.HEAD, "/actuator/health/liveness"),
                        // allow access to /actuator/health/readiness for OpenShift Readiness Check
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/health/readiness"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.HEAD, "/actuator/health/readiness"),
                        // allow access to opean-api endpoints
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/v3/api-docs"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/v3/api-docs.yaml"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/v3/api-docs/**"),
                        // allow access to swagger-ui
                        PathPatternRequestMatcher.withDefaults().matcher("/swagger-ui/**"),
                        // allow access to SBOM endpoints
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/sbom"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/sbom/application"),
                        // allow access to /actuator/metrics for Prometheus monitoring in OpenShift
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/actuator/metrics"),
                        // published content reads for the public site
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/public/**"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.HEAD, "/public/**"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/api/public/**"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.HEAD, "/api/public/**"),
                        // first-run setup while the CMS is uninstalled
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/public/setup"),
                        PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/public/setup"),
                        // keep public 404s from turning into 401 on the error dispatch
                        PathPatternRequestMatcher.withDefaults().matcher("/error"))
                        .permitAll())
                .authorizeHttpRequests((requests) -> requests
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oAuth2ResourceServerConfigurer -> keycloakPermissionsAuthoritiesConverter.ifPresentOrElse(
                        converter -> oAuth2ResourceServerConfigurer.jwt(jwtConfigurer -> {
                            log.info("Using permission-based authorization. Start without 'keycloak-permissions' profile to use role-based authorization.");
                            final JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
                            jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(converter);
                            jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter);
                        }),
                        () -> {
                            log.info("Using role-based authorization. Start with 'keycloak-permissions' profile to use permission-based authorization.");
                            oAuth2ResourceServerConfigurer.jwt(Customizer.withDefaults());
                        }));
        http.addFilterAfter(userProfileSyncFilter, BearerTokenAuthenticationFilter.class);

        return http.build();
    }

}
