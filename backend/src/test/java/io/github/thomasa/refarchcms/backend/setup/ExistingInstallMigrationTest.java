package io.github.thomasa.refarchcms.backend.setup;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.thomasa.refarchcms.backend.TestUtils;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class ExistingInstallMigrationTest {

    @Container
    @SuppressWarnings("unused")
    private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
            DockerImageName.parse(TestUtils.getImageFromDockerCompose("postgres")));

    @Test
    void givenExistingFirstSchema_thenLockSetup() {
        final DataSource dataSource = dataSource();
        migrateTo(dataSource, "001");

        new ExistingInstallMigrationStrategy(dataSource).migrate(flyway(dataSource, null));

        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isTrue();
    }

    @Test
    void givenExistingUserProfileTableWithoutRows_thenLockSetup() {
        final DataSource dataSource = dataSource();
        migrateTo(dataSource, "003");

        new ExistingInstallMigrationStrategy(dataSource).migrate(flyway(dataSource, null));

        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject("select count(*) from user_profile", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isTrue();
    }

    @Test
    void givenInterruptedUpgradeAfterFlyway_thenLockSetupOnRestart() {
        final DataSource dataSource = dataSource();
        migrateTo(dataSource, "003");
        final ExistingInstallMigrationStrategy strategy = new ExistingInstallMigrationStrategy(dataSource);

        strategy.rememberExistingInstall();
        flyway(dataSource, null).migrate();

        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isFalse();

        strategy.migrate(flyway(dataSource, null));

        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isTrue();
    }

    @Test
    void givenFreshInstallInterruptedAfterUserProfile_thenLeaveSetupOpen() {
        final DataSource dataSource = dataSource();
        final ExistingInstallMigrationStrategy strategy = new ExistingInstallMigrationStrategy(dataSource);

        strategy.prepareInstallMarkers();
        migrateTo(dataSource, "003");
        strategy.migrate(flyway(dataSource, null));

        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isFalse();
    }

    @Test
    void givenFreshDatabase_thenLeaveSetupOpen() {
        final DataSource dataSource = dataSource();

        new ExistingInstallMigrationStrategy(dataSource).migrate(flyway(dataSource, null));

        final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        assertThat(jdbcTemplate.queryForObject("select installed from site_settings", Boolean.class)).isFalse();
    }

    private static DataSource dataSource() {
        final String schema = "upgrade_" + System.nanoTime();
        final DataSource adminDataSource = new DriverManagerDataSource(
                POSTGRE_SQL_CONTAINER.getJdbcUrl(),
                POSTGRE_SQL_CONTAINER.getUsername(),
                POSTGRE_SQL_CONTAINER.getPassword());
        new JdbcTemplate(adminDataSource).execute("create schema " + schema);
        return new DriverManagerDataSource(
                POSTGRE_SQL_CONTAINER.getJdbcUrl() + "&currentSchema=" + schema,
                POSTGRE_SQL_CONTAINER.getUsername(),
                POSTGRE_SQL_CONTAINER.getPassword());
    }

    private static void migrateTo(final DataSource dataSource, final String target) {
        flyway(dataSource, target).migrate();
    }

    private static Flyway flyway(final DataSource dataSource, final String target) {
        final var configuration = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/schema");
        if (target != null) {
            configuration.target(target);
        }
        return configuration.load();
    }
}
