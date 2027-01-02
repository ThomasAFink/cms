package io.github.thomasa.refarchcms.backend.setup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.thomasa.refarchcms.backend.TestUtils;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class SetupProvisioningStoreTest {

    @Container
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    @Test
    void givenRolledBackSetupTransaction_thenKeepProvisioningNonce() {
        final DataSource dataSource = dataSource();
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration/schema").load().migrate();

        final DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(dataSource);
        final SetupProvisioningStore store = new SetupProvisioningStore(dataSource, transactionManager);
        final TransactionTemplate outer = new TransactionTemplate(transactionManager);
        final AtomicReference<String> originalNonce = new AtomicReference<>();
        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject(
                "select count(*) from setup_admin_provisioning where username = ?", Integer.class, "setuprollback"))
                .isZero();

        outer.executeWithoutResult(status -> {
            originalNonce.set(store.nonceFor("setuprollback"));
            status.setRollbackOnly();
        });

        assertThat(originalNonce.get()).isNotBlank();
        assertThat(jdbcTemplate.queryForObject(
                "select nonce from setup_admin_provisioning where username = ?", String.class, "setuprollback"))
                .isEqualTo(originalNonce.get());
        assertThat(store.nonceFor("setuprollback")).isEqualTo(originalNonce.get());
    }

    @Test
    void givenCaseVariantUsernames_thenShareProvisioningNonce() {
        final DataSource dataSource = dataSource();
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration/schema").load().migrate();

        final SetupProvisioningStore store = new SetupProvisioningStore(
                dataSource, new DataSourceTransactionManager(dataSource));
        final String nonce = store.nonceFor("SetupAdmin");

        assertThat(store.nonceFor("setupadmin")).isEqualTo(nonce);
        assertThat(store.nonceFor("otheradmin")).isNotEqualTo(nonce);
    }

    @Test
    void givenLowercaseUsernameExpansion_thenRejectOversizedKey() {
        final DataSource dataSource = dataSource();
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration/schema").load().migrate();

        final SetupProvisioningStore store = new SetupProvisioningStore(
                dataSource, new DataSourceTransactionManager(dataSource));

        assertThatThrownBy(() -> store.nonceFor("\u0130".repeat(128)))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(exception -> ((ResponseStatusException) exception).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private static DataSource dataSource() {
        return new DriverManagerDataSource(
                POSTGRE_SQL_CONTAINER.getJdbcUrl(),
                POSTGRE_SQL_CONTAINER.getUsername(),
                POSTGRE_SQL_CONTAINER.getPassword());
    }
}
