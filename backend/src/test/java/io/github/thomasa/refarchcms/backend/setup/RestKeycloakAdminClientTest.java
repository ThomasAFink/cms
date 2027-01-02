package io.github.thomasa.refarchcms.backend.setup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.thomasa.refarchcms.backend.TestUtils;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class RestKeycloakAdminClientTest {

    @Container
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    private HttpServer keycloak;
    private ExecutorService keycloakExecutor;
    private final AtomicInteger createCalls = new AtomicInteger();
    private final AtomicReference<String> createdNonce = new AtomicReference<>();
    private final AtomicReference<String> retryNonce = new AtomicReference<>();
    private final AtomicReference<String> recoveredEmail = new AtomicReference<>();
    private boolean failNextLookup;

    @BeforeEach
    void setUp() throws IOException {
        createCalls.set(0);
        createdNonce.set(null);
        retryNonce.set(null);
        recoveredEmail.set(null);
        failNextLookup = false;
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
    void givenCreateTimeoutAndFailedLookup_thenRetryRecoversOwnedUser() {
        final RestKeycloakAdminClient client = client();
        failNextLookup = true;

        assertThatThrownBy(() -> client.createAdminUser("setupadmin", "setupadmin@local.cms", "setup-pass"))
                .isInstanceOf(ResponseStatusException.class);

        assertThat(createdNonce.get()).isNotBlank();
        assertThat(client.createAdminUser("setupadmin", "changed@local.cms", "setup-pass")).isEqualTo("user-1");
        assertThat(createCalls.get()).isEqualTo(2);
        assertThat(retryNonce.get()).isEqualTo(createdNonce.get());
        assertThat(recoveredEmail.get()).isEqualTo("changed@local.cms");
    }

    @Test
    void givenAdminRoleUsers_thenReportAdminExists() {
        assertThat(client().hasAdminUser()).isTrue();
    }

    private RestKeycloakAdminClient client() {
        final DataSource dataSource = new DriverManagerDataSource(
                POSTGRE_SQL_CONTAINER.getJdbcUrl(),
                POSTGRE_SQL_CONTAINER.getUsername(),
                POSTGRE_SQL_CONTAINER.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration/schema").load().migrate();

        final KeycloakAdminProperties properties = new KeycloakAdminProperties();
        properties.setUrl("http://127.0.0.1:" + keycloak.getAddress().getPort());
        properties.setRealm("local_realm");
        properties.setClientId("cms");
        properties.setAdminUsername("admin");
        properties.setAdminPassword("admin");

        final MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("local");
        final SetupProvisioningStore store = new SetupProvisioningStore(
                dataSource, new DataSourceTransactionManager(dataSource));
        final RestKeycloakAdminClient client = new RestKeycloakAdminClient(
                properties, RestClient.builder(), ClientHttpRequestFactoryBuilder.detect(), environment, store, 1);
        client.validateKeycloakUrl();
        return client;
    }

    private void handle(final HttpExchange exchange) throws IOException {
        final String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/protocol/openid-connect/token")) {
            write(exchange, 200, "{\"access_token\":\"token\"}");
            return;
        }
        if (path.endsWith("/users/profile")) {
            if ("PUT".equals(exchange.getRequestMethod())) {
                write(exchange, 204, "");
                return;
            }
            write(exchange, 200,
                    "{\"attributes\":[{\"name\":\"username\"}],\"unmanagedAttributePolicy\":null}");
            return;
        }
        if ("POST".equals(exchange.getRequestMethod()) && path.endsWith("/users")) {
            final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            final int call = createCalls.incrementAndGet();
            if (call == 1) {
                createdNonce.set(extractNonce(body));
                try {
                    Thread.sleep(1500);
                } catch (final InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
                write(exchange, 201, "");
                return;
            }
            retryNonce.set(extractNonce(body));
            write(exchange, 409, "{\"error\":\"exists\"}");
            return;
        }
        if ("GET".equals(exchange.getRequestMethod()) && path.endsWith("/users")) {
            if (failNextLookup) {
                failNextLookup = false;
                write(exchange, 500, "{\"error\":\"lookup failed\"}");
                return;
            }
            write(exchange, 200,
                    "[{\"id\":\"user-1\",\"username\":\"setupadmin\",\"email\":\"setupadmin@local.cms\","
                            + "\"attributes\":{\"cmsSetupNonce\":[\"" + createdNonce.get() + "\"]}}]");
            return;
        }
        if ("PUT".equals(exchange.getRequestMethod()) && path.endsWith("/users/user-1")) {
            final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            recoveredEmail.set(extractJsonString(body, "email"));
            write(exchange, 204, "");
            return;
        }
        if (path.contains("/reset-password") || path.contains("/role-mappings/")) {
            write(exchange, 204, "");
            return;
        }
        if (path.endsWith("/clients")) {
            write(exchange, 200, "[{\"id\":\"client-uuid\"}]");
            return;
        }
        if (path.endsWith("/roles/admin/users")) {
            write(exchange, 200, "[{\"id\":\"user-1\",\"username\":\"admin\"}]");
            return;
        }
        if (path.endsWith("/roles/admin")) {
            write(exchange, 200, "{\"id\":\"role-1\",\"name\":\"admin\"}");
            return;
        }
        write(exchange, 404, "");
    }

    private static String extractNonce(final String body) {
        final String marker = "\"cmsSetupNonce\":[\"";
        final int start = body.indexOf(marker);
        if (start < 0) {
            return "";
        }
        final int valueStart = start + marker.length();
        return body.substring(valueStart, body.indexOf('"', valueStart));
    }

    private static String extractJsonString(final String body, final String field) {
        final String marker = "\"" + field + "\":\"";
        final int start = body.indexOf(marker);
        if (start < 0) {
            return "";
        }
        final int valueStart = start + marker.length();
        return body.substring(valueStart, body.indexOf('"', valueStart));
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
