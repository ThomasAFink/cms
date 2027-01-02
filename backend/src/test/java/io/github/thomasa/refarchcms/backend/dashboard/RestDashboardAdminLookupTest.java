package io.github.thomasa.refarchcms.backend.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.client.RestClient;

class RestDashboardAdminLookupTest {

    private HttpServer keycloak;
    private ExecutorService keycloakExecutor;
    private final AtomicReference<String> tokenBody = new AtomicReference<>();
    private final AtomicReference<String> roleUsersPath = new AtomicReference<>();
    private boolean ordinaryUsersOnly;

    @BeforeEach
    void setUp() throws IOException {
        tokenBody.set(null);
        roleUsersPath.set(null);
        ordinaryUsersOnly = false;
        keycloak = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        keycloakExecutor = Executors.newCachedThreadPool();
        keycloak.setExecutor(keycloakExecutor);
        keycloak.createContext("/", this::handle);
        keycloak.start();
    }

    @AfterEach
    void tearDown() {
        if (keycloak != null) {
            keycloak.stop(0);
        }
        if (keycloakExecutor != null) {
            keycloakExecutor.shutdownNow();
        }
    }

    @Test
    void givenAdminRoleUsers_thenReportAdminExists() {
        assertThat(lookup().hasAdminUser()).isTrue();
        assertThat(tokenBody.get()).contains("grant_type=client_credentials");
        assertThat(roleUsersPath.get()).endsWith("/roles/admin/users");
    }

    @Test
    void givenOnlyOrdinaryUsers_thenReportMissingAdmin() {
        ordinaryUsersOnly = true;

        assertThat(lookup().hasAdminUser()).isFalse();
        assertThat(roleUsersPath.get()).endsWith("/roles/admin/users");
    }

    @Test
    void givenMissingRuntimeSecret_thenRejectLookup() {
        assertThatThrownBy(() -> lookup(" ").hasAdminUser()).isInstanceOf(IllegalStateException.class);
    }

    private RestDashboardAdminLookup lookup() {
        return lookup("cms_backend_secret");
    }

    private RestDashboardAdminLookup lookup(final String clientSecret) {
        final DashboardKeycloakProperties properties = new DashboardKeycloakProperties();
        properties.setUrl("http://127.0.0.1:" + keycloak.getAddress().getPort());
        properties.setRealm("local_realm");
        properties.setCmsClientId("local");
        properties.setClientId("cms-backend");
        properties.setClientSecret(clientSecret);

        final MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("local");
        return new RestDashboardAdminLookup(
                properties, RestClient.builder(), ClientHttpRequestFactoryBuilder.detect(), environment, 1);
    }

    private void handle(final HttpExchange exchange) throws IOException {
        final String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/protocol/openid-connect/token")) {
            tokenBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            write(exchange, 200, "{\"access_token\":\"token\"}");
            return;
        }
        if (path.endsWith("/roles/admin/users")) {
            roleUsersPath.set(path);
            if (ordinaryUsersOnly) {
                write(exchange, 200, "[]");
                return;
            }
            write(exchange, 200, "[{\"id\":\"user-1\",\"username\":\"admin\"}]");
            return;
        }
        if ("GET".equals(exchange.getRequestMethod()) && path.endsWith("/users")) {
            write(exchange, 200, "[{\"id\":\"user-9\",\"username\":\"editor\"}]");
            return;
        }
        if (path.contains("/clients")) {
            write(exchange, 200, "[{\"id\":\"client-uuid\"}]");
            return;
        }
        write(exchange, 404, "");
    }

    private static void write(final HttpExchange exchange, final int status, final String body) throws IOException {
        final byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
        if (status != 204) {
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        } else {
            exchange.close();
        }
    }
}
