package io.github.thomasa.refarchcms.backend.setup;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/// Keycloak Admin REST client used only while first-run setup is open.
@Component
@Profile("!test")
@RequiredArgsConstructor
public class RestKeycloakAdminClient implements KeycloakAdminClient {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new ParameterizedTypeReference<>() {
    };
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";

    private final KeycloakAdminProperties properties;
    private final RestClient.Builder restClientBuilder;

    @Override
    public String createAdminUser(final String username, final String email, final String password) {
        final RestClient client = restClientBuilder.build();
        final String token = adminToken(client);
        createUser(client, token, username, email);

        final String userId = findUserId(client, token, username);
        client.put()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users/{id}/reset-password",
                        properties.getRealm(), userId)
                .contentType(MediaType.APPLICATION_JSON)
                .header(AUTHORIZATION, BEARER + token)
                .body(Map.of("type", "password", "value", password, "temporary", false))
                .retrieve()
                .toBodilessEntity();

        final String clientUuid = findClientUuid(client, token);
        final Map<String, Object> adminRole = findAdminRole(client, token, clientUuid);
        assignAdminRole(client, token, userId, clientUuid, adminRole);
        return userId;
    }

    private void createUser(final RestClient client, final String token, final String username, final String email) {
        try {
            client.post()
                    .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users", properties.getRealm())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(AUTHORIZATION, BEARER + token)
                    .body(Map.of(
                            "username", username,
                            "email", email,
                            "enabled", true,
                            "emailVerified", true))
                    .retrieve()
                    .toBodilessEntity();
        } catch (final RestClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Keycloak user already exists", exception);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not create the Keycloak admin", exception);
        }
    }

    private void assignAdminRole(final RestClient client, final String token, final String userId,
            final String clientUuid, final Map<String, Object> adminRole) {
        try {
            client.post()
                    .uri(properties.getUrl()
                            + "/auth/admin/realms/{realm}/users/{id}/role-mappings/clients/{clientUuid}",
                            properties.getRealm(), userId, clientUuid)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(AUTHORIZATION, BEARER + token)
                    .body(List.of(adminRole))
                    .retrieve()
                    .toBodilessEntity();
        } catch (final RestClientResponseException exception) {
            if (exception.getStatusCode().value() != HttpStatus.CONFLICT.value()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not assign the CMS admin role", exception);
            }
        }
    }

    private String adminToken(final RestClient client) {
        final MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", "admin-cli");
        form.add("username", properties.getAdminUsername());
        form.add("password", properties.getAdminPassword());
        final Map<String, Object> token = client.post()
                .uri(properties.getUrl() + "/auth/realms/master/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(MAP_TYPE);
        if (token == null || token.get("access_token") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak admin login failed");
        }
        return token.get("access_token").toString();
    }

    private String findUserId(final RestClient client, final String token, final String username) {
        final List<Map<String, Object>> users = client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users?username={username}&exact=true",
                        properties.getRealm(), username)
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(LIST_OF_MAPS);
        if (users == null || users.isEmpty() || users.getFirst().get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Created Keycloak user was not found");
        }
        return users.getFirst().get("id").toString();
    }

    private String findClientUuid(final RestClient client, final String token) {
        final List<Map<String, Object>> clients = client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/clients?clientId={clientId}",
                        properties.getRealm(), properties.getClientId())
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(LIST_OF_MAPS);
        if (clients == null || clients.isEmpty() || clients.getFirst().get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "CMS Keycloak client was not found");
        }
        return clients.getFirst().get("id").toString();
    }

    private Map<String, Object> findAdminRole(final RestClient client, final String token, final String clientUuid) {
        final Map<String, Object> role = client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/clients/{clientUuid}/roles/admin",
                        properties.getRealm(), clientUuid)
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(MAP_TYPE);
        if (role == null || role.get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "CMS admin role was not found");
        }
        return role;
    }
}
