package io.github.thomasa.refarchcms.backend.setup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class KeycloakSetupNonceLiveTest {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new ParameterizedTypeReference<>() {
    };

    @Test
    void givenDeclaredSetupNonce_thenKeycloakKeepsAttribute() {
        final RestClient client = RestClient.builder()
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults()
                                .withConnectTimeout(Duration.ofSeconds(5))
                                .withReadTimeout(Duration.ofSeconds(10))))
                .build();
        final String token;
        try {
            token = adminToken(client);
        } catch (final RestClientException exception) {
            assumeTrue(false, "Local Keycloak is not reachable");
            return;
        }

        final String username = "nonce-live-" + UUID.randomUUID();
        final String nonce = UUID.randomUUID().toString();
        declareSetupNonceAttribute(client, token);
        try {
            client.post()
                    .uri("http://keycloak:8100/auth/admin/realms/local_realm/users")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + token)
                    .body(Map.of(
                            "username", username,
                            "enabled", true,
                            "attributes", Map.of("cmsSetupNonce", List.of(nonce))))
                    .retrieve()
                    .toBodilessEntity();

            final List<Map<String, Object>> users = client.get()
                    .uri("http://keycloak:8100/auth/admin/realms/local_realm/users?username={username}&exact=true",
                            username)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(LIST_OF_MAPS);
            assertThat(users).isNotEmpty();
            assertThat(users.getFirst().get("attributes")).isInstanceOf(Map.class);
            @SuppressWarnings("unchecked")
            final Map<String, Object> attributes = (Map<String, Object>) users.getFirst().get("attributes");
            assertThat(attributes.get("cmsSetupNonce")).isEqualTo(List.of(nonce));
        } finally {
            final List<Map<String, Object>> users = client.get()
                    .uri("http://keycloak:8100/auth/admin/realms/local_realm/users?username={username}&exact=true",
                            username)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(LIST_OF_MAPS);
            if (users != null && !users.isEmpty() && users.getFirst().get("id") != null) {
                client.delete()
                        .uri("http://keycloak:8100/auth/admin/realms/local_realm/users/{id}",
                                users.getFirst().get("id"))
                        .header("Authorization", "Bearer " + token)
                        .retrieve()
                        .toBodilessEntity();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void declareSetupNonceAttribute(final RestClient client, final String token) {
        final Map<String, Object> profile = client.get()
                .uri("http://keycloak:8100/auth/admin/realms/local_realm/users/profile")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(MAP_TYPE);
        if (profile == null || !(profile.get("attributes") instanceof List<?> attributes)) {
            throw new RestClientException("Keycloak user profile was not found");
        }
        final boolean declared = attributes.stream()
                .filter(Map.class::isInstance)
                .map(attribute -> (Map<String, Object>) attribute)
                .anyMatch(attribute -> "cmsSetupNonce".equals(attribute.get("name")));
        if (declared) {
            return;
        }
        final List<Object> updated = new ArrayList<>(attributes);
        updated.add(Map.of(
                "name", "cmsSetupNonce",
                "displayName", "CMS setup nonce",
                "multivalued", true,
                "permissions", Map.of("view", List.of("admin"), "edit", List.of("admin"))));
        profile.put("attributes", updated);
        client.put()
                .uri("http://keycloak:8100/auth/admin/realms/local_realm/users/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .body(profile)
                .retrieve()
                .toBodilessEntity();
    }

    private static String adminToken(final RestClient client) {
        final MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", "admin-cli");
        form.add("username", "admin");
        form.add("password", "admin");
        final Map<String, Object> token = client.post()
                .uri("http://keycloak:8100/auth/realms/master/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(MAP_TYPE);
        if (token == null || token.get("access_token") == null) {
            throw new RestClientException("Keycloak admin login failed");
        }
        return token.get("access_token").toString();
    }
}
