package io.github.thomasa.refarchcms.backend.dashboard;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/// Reads CMS admin-role membership with a read-only Keycloak service account.
@Component
@Profile("!test")
public class RestDashboardAdminLookup implements DashboardAdminLookup {

    /* package */ static final int KEYCLOAK_FETCH_TIMEOUT = 30;

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new ParameterizedTypeReference<>() {
    };
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";

    private final DashboardKeycloakProperties properties;
    private final RestClient.Builder restClientBuilder;
    private final ClientHttpRequestFactory requestFactory;
    private final Environment environment;

    @Autowired
    public RestDashboardAdminLookup(final DashboardKeycloakProperties properties,
            final RestClient.Builder restClientBuilder, final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder,
            final Environment environment) {
        this(properties, restClientBuilder, requestFactoryBuilder, environment, KEYCLOAK_FETCH_TIMEOUT);
    }

    /* package */ RestDashboardAdminLookup(final DashboardKeycloakProperties properties,
            final RestClient.Builder restClientBuilder, final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder,
            final Environment environment, final int timeoutSeconds) {
        this.properties = properties;
        this.restClientBuilder = restClientBuilder;
        this.requestFactory = requestFactoryBuilder.build(
                HttpClientSettings.defaults()
                        .withConnectTimeout(Duration.ofSeconds(timeoutSeconds))
                        .withReadTimeout(Duration.ofSeconds(timeoutSeconds)));
        this.environment = environment;
    }

    @Override
    public boolean hasAdminUser() {
        validateRuntimeConfiguration();
        final RestClient client = restClientBuilder.requestFactory(requestFactory).build();
        try {
            final String token = serviceAccountToken(client);
            final String clientUuid = findCmsClientUuid(client, token);
            final List<Map<String, Object>> users = client.get()
                    .uri(properties.getUrl() + "/auth/admin/realms/{realm}/clients/{clientUuid}/roles/admin/users",
                            properties.getRealm(), clientUuid)
                    .header(AUTHORIZATION, BEARER + token)
                    .retrieve()
                    .body(LIST_OF_MAPS);
            return users != null && !users.isEmpty();
        } catch (final RestClientResponseException | ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not read CMS admin users", exception);
        }
    }

    /// Runtime membership checks need a configured service account and HTTPS outside local.
    /* package */ void validateRuntimeConfiguration() {
        requireConfigured(properties.getUrl());
        requireConfigured(properties.getRealm());
        requireConfigured(properties.getCmsClientId());
        requireConfigured(properties.getClientId());
        requireConfigured(properties.getClientSecret());
        requireHttpsUnlessLocal(properties.getUrl());
    }

    private static void requireConfigured(final String value) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException("cms.dashboard.keycloak is not fully configured");
        }
    }

    private void requireHttpsUnlessLocal(final String url) {
        if (url.startsWith("https://") || environment.acceptsProfiles(Profiles.of("local"))) {
            return;
        }
        throw new IllegalStateException("cms.dashboard.keycloak.url must use HTTPS outside the local profile");
    }

    private String serviceAccountToken(final RestClient client) {
        final MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        final Map<String, Object> token = client.post()
                .uri(properties.getUrl() + "/auth/realms/{realm}/protocol/openid-connect/token", properties.getRealm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(MAP_TYPE);
        if (token == null || token.get("access_token") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak dashboard client login failed");
        }
        return token.get("access_token").toString();
    }

    private String findCmsClientUuid(final RestClient client, final String token) {
        final List<Map<String, Object>> clients = client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/clients?clientId={clientId}",
                        properties.getRealm(), properties.getCmsClientId())
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(LIST_OF_MAPS);
        if (clients == null || clients.isEmpty() || clients.getFirst().get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "CMS Keycloak client was not found");
        }
        return clients.getFirst().get("id").toString();
    }
}
