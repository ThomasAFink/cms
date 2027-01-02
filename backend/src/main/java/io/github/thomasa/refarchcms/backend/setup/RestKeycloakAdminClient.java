package io.github.thomasa.refarchcms.backend.setup;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/// Keycloak Admin REST client used only while first-run setup is open.
@Component
@Profile("!test")
@Slf4j
public class RestKeycloakAdminClient implements KeycloakAdminClient {

    /* package */ static final int KEYCLOAK_FETCH_TIMEOUT = 30;

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new ParameterizedTypeReference<>() {
    };
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";
    /* package */ static final String SETUP_NONCE_ATTRIBUTE = "cmsSetupNonce";
    private static final String ATTRIBUTES = "attributes";

    private final KeycloakAdminProperties properties;
    private final RestClient.Builder restClientBuilder;
    private final ClientHttpRequestFactory requestFactory;
    private final Environment environment;
    private final SetupProvisioningStore provisioningStore;

    @Autowired
    public RestKeycloakAdminClient(final KeycloakAdminProperties properties, final RestClient.Builder restClientBuilder,
            final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder, final Environment environment,
            final SetupProvisioningStore provisioningStore) {
        this(properties, restClientBuilder, requestFactoryBuilder, environment, provisioningStore,
                KEYCLOAK_FETCH_TIMEOUT);
    }

    /* package */ RestKeycloakAdminClient(final KeycloakAdminProperties properties,
            final RestClient.Builder restClientBuilder, final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder,
            final Environment environment, final SetupProvisioningStore provisioningStore, final int timeoutSeconds) {
        this.properties = properties;
        this.restClientBuilder = restClientBuilder;
        this.requestFactory = requestFactoryBuilder.build(
                HttpClientSettings.defaults()
                        .withConnectTimeout(Duration.ofSeconds(timeoutSeconds))
                        .withReadTimeout(Duration.ofSeconds(timeoutSeconds)));
        this.environment = environment;
        this.provisioningStore = provisioningStore;
    }

    /// Installed deployments may start without a setup URL, so HTTPS is checked only when setup talks
    /// to Keycloak.
    /* package */ void validateKeycloakUrl() {
        requireHttpsUnlessLocal(properties.getUrl(), environment);
    }

    @Override
    public String createAdminUser(final String username, final String email, final String password) {
        validateKeycloakUrl();
        final RestClient client = client();
        final String token = adminToken(client);
        ensureSetupNonceAttribute(client, token);
        final String nonce = provisioningStore.nonceFor(username);

        String userId = null;
        boolean owned = false;
        try {
            owned = createOrRecoverUser(client, token, username, email, nonce);
            userId = findUserId(client, token, username);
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
        } catch (final RuntimeException exception) {
            if (owned) {
                deleteCreatedUser(client, token, username, userId);
            }
            throw exception;
        }
    }

    @Override
    public boolean hasAdminUser() {
        validateKeycloakUrl();
        final RestClient client = client();
        try {
            final String token = adminToken(client);
            final String clientUuid = findClientUuid(client, token);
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

    @Override
    public void deleteAdminUser(final String subject) {
        validateKeycloakUrl();
        final RestClient client = client();
        final String token = adminToken(client);
        try {
            client.delete()
                    .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users/{id}",
                            properties.getRealm(), subject)
                    .header(AUTHORIZATION, BEARER + token)
                    .retrieve()
                    .toBodilessEntity();
        } catch (final RestClientResponseException exception) {
            if (exception.getStatusCode().value() != HttpStatus.NOT_FOUND.value()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not delete the incomplete Keycloak admin",
                        exception);
            }
        }
    }

    /// Keycloak 26 drops undeclared user attributes, so the setup nonce must be on the realm profile.
    @SuppressWarnings("unchecked")
    private void ensureSetupNonceAttribute(final RestClient client, final String token) {
        final Map<String, Object> profile = client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users/profile", properties.getRealm())
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(MAP_TYPE);
        if (profile == null || !(profile.get(ATTRIBUTES) instanceof List<?> attributes)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Keycloak user profile was not found");
        }
        final boolean declared = attributes.stream()
                .filter(Map.class::isInstance)
                .map(attribute -> (Map<String, Object>) attribute)
                .anyMatch(attribute -> SETUP_NONCE_ATTRIBUTE.equals(attribute.get("name")));
        if (declared) {
            return;
        }
        final List<Object> updated = new ArrayList<>(attributes);
        updated.add(Map.of(
                "name", SETUP_NONCE_ATTRIBUTE,
                "displayName", "CMS setup nonce",
                "multivalued", true,
                "permissions", Map.of("view", List.of("admin"), "edit", List.of("admin"))));
        profile.put(ATTRIBUTES, updated);
        client.put()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users/profile", properties.getRealm())
                .contentType(MediaType.APPLICATION_JSON)
                .header(AUTHORIZATION, BEARER + token)
                .body(profile)
                .retrieve()
                .toBodilessEntity();
    }

    /// Removes a user this setup call created so a later retry can reuse the username.
    private void deleteCreatedUser(final RestClient client, final String token, final String username,
            final String knownUserId) {
        try {
            final String userId = knownUserId != null ? knownUserId : findUserId(client, token, username);
            deleteAdminUser(userId);
        } catch (final RuntimeException deleteException) {
            log.warn("Could not delete the incomplete Keycloak setup user {}.", username, deleteException);
        }
    }

    /// Creates the setup admin, or recovers an incomplete user that carries this attempt's nonce.
    ///
    /// @return true when this setup attempt owns the Keycloak user
    private boolean createOrRecoverUser(final RestClient client, final String token, final String username,
            final String email, final String nonce) {
        try {
            client.post()
                    .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users", properties.getRealm())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(AUTHORIZATION, BEARER + token)
                    .body(setupUser(username, email, nonce))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (final RestClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
                if (recoverOwnedUser(client, token, username, email, nonce)) {
                    return true;
                }
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Keycloak user already exists", exception);
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not create the Keycloak admin", exception);
        } catch (final ResourceAccessException exception) {
            if (recoverOwnedUser(client, token, username, email, nonce)) {
                return true;
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not create the Keycloak admin", exception);
        }
    }

    private boolean recoverOwnedUser(final RestClient client, final String token, final String username,
            final String email, final String nonce) {
        try {
            final List<Map<String, Object>> users = findUsers(client, token, username);
            if (users == null || users.isEmpty() || !nonceMatches(users.getFirst().get(ATTRIBUTES), nonce)) {
                return false;
            }
            reconcileOwnedUser(client, token, users.getFirst(), username, email);
            return true;
        } catch (final ResponseStatusException exception) {
            throw exception;
        } catch (final RuntimeException exception) {
            log.debug("Could not read the Keycloak setup nonce for {}.", username, exception);
            return false;
        }
    }

    /// Keycloak Verify Profile requires first and last name, and a retry may submit a new email.
    private void reconcileOwnedUser(final RestClient client, final String token, final Map<String, Object> user,
            final String username, final String email) {
        final Object userId = user.get("id");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Created Keycloak user was not found");
        }
        if (email.equals(user.get("email")) && username.equals(user.get("firstName"))
                && username.equals(user.get("lastName"))) {
            return;
        }
        user.put("email", email);
        user.put("firstName", username);
        user.put("lastName", username);
        try {
            client.put()
                    .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users/{id}",
                            properties.getRealm(), userId.toString())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(AUTHORIZATION, BEARER + token)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();
        } catch (final RestClientResponseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not update the Keycloak admin", exception);
        }
    }

    private static Map<String, Object> setupUser(final String username, final String email, final String nonce) {
        return Map.of(
                "username", username,
                "email", email,
                "firstName", username,
                "lastName", username,
                "enabled", true,
                "emailVerified", true,
                ATTRIBUTES, Map.of(SETUP_NONCE_ATTRIBUTE, List.of(nonce)));
    }

    private static boolean nonceMatches(final Object attributes, final String nonce) {
        if (!(attributes instanceof Map<?, ?> attributeMap)) {
            return false;
        }
        final Object values = attributeMap.get(SETUP_NONCE_ATTRIBUTE);
        if (values instanceof List<?> nonceValues) {
            return nonceValues.stream().anyMatch(nonce::equals);
        }
        return nonce.equals(values);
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
        final List<Map<String, Object>> users = findUsers(client, token, username);
        if (users == null || users.isEmpty() || users.getFirst().get("id") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Created Keycloak user was not found");
        }
        return users.getFirst().get("id").toString();
    }

    private List<Map<String, Object>> findUsers(final RestClient client, final String token, final String username) {
        return client.get()
                .uri(properties.getUrl() + "/auth/admin/realms/{realm}/users?username={username}&exact=true",
                        properties.getRealm(), username)
                .header(AUTHORIZATION, BEARER + token)
                .retrieve()
                .body(LIST_OF_MAPS);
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

    private RestClient client() {
        return restClientBuilder.requestFactory(requestFactory).build();
    }

    private static void requireHttpsUnlessLocal(final String url, final Environment environment) {
        if (url.startsWith("https://") || environment.acceptsProfiles(Profiles.of("local"))) {
            return;
        }
        throw new IllegalStateException("cms.setup.keycloak.url must use HTTPS outside the local profile");
    }
}
