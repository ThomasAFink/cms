package io.github.thomasa.refarchcms.backend.setup;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.jdbc.core.JdbcTemplate;

/// Locks first-run setup when this process upgrades a CMS database that already has Flyway history.
public class ExistingInstallMigrationStrategy implements FlywayMigrationStrategy {

    /* package */ static final String LOCK_TABLE = "existing_install_lock";
    /* package */ static final String FRESH_INSTALL_TABLE = "fresh_install_marker";
    /* package */ static final String META_SCHEMA = "cms_meta";

    private static final String TABLE_EXISTS = """
            select exists (
                select 1
                from information_schema.tables
                where table_schema = ?
                  and table_name = ?
            )
            """;

    private static final String CREATE_LOCK_TABLE = """
            create table if not exists existing_install_lock (
                locked boolean primary key
            )
            """;

    private static final String RECORD_LOCK = """
            insert into existing_install_lock (locked)
            values (true)
            on conflict do nothing
            """;

    private static final String CREATE_META_SCHEMA = "create schema if not exists cms_meta";

    private static final String CREATE_FRESH_INSTALL_TABLE = """
            create table if not exists cms_meta.fresh_install_marker (
                schema_name text primary key
            )
            """;

    private static final String RECORD_FRESH_INSTALL = """
            insert into cms_meta.fresh_install_marker (schema_name)
            values (current_schema())
            on conflict do nothing
            """;

    private static final String FRESH_INSTALL_RECORDED = """
            select exists (
                select 1
                from cms_meta.fresh_install_marker
                where schema_name = current_schema()
            )
            """;

    private static final String MARK_INSTALLED = """
            update site_settings
            set installed = true,
                site_title = coalesce(site_title, 'RefArch CMS'),
                locale = coalesce(locale, 'en'),
                deployment_profile = coalesce(deployment_profile, 'PUBLIC'),
                theme_id = coalesce(theme_id, 'starter'),
                installed_at = coalesce(installed_at, current_timestamp)
            where id = 'aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee'
              and installed = false
            """;

    private final JdbcTemplate jdbcTemplate;

    public ExistingInstallMigrationStrategy(final DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void migrate(final Flyway flyway) {
        prepareInstallMarkers();
        flyway.migrate();
        if (tableExists(LOCK_TABLE)) {
            jdbcTemplate.update(MARK_INSTALLED);
        }
    }

    /// Marks a brand-new database, then records an upgrade lock for older CMS schemas.
    /* package */ void prepareInstallMarkers() {
        recordFreshInstallIfEmpty();
        rememberExistingInstall();
    }

    /// Marks an empty database before Flyway so a later restart is not treated as an upgrade.
    /* package */ void recordFreshInstallIfEmpty() {
        if (!tableExists("flyway_schema_history") && !tableExists("user_profile") && !tableExists("site_settings")) {
            jdbcTemplate.execute(CREATE_META_SCHEMA);
            jdbcTemplate.execute(CREATE_FRESH_INSTALL_TABLE);
            jdbcTemplate.update(RECORD_FRESH_INSTALL);
        }
    }

    /// Records the upgrade before Flyway so a restart still locks setup if the process
    /// stops mid-upgrade.
    /* package */ void rememberExistingInstall() {
        if (tableExists("flyway_schema_history") && !tableExists("site_settings") && !freshInstallRecorded()) {
            jdbcTemplate.execute(CREATE_LOCK_TABLE);
            jdbcTemplate.update(RECORD_LOCK);
        }
    }

    private boolean freshInstallRecorded() {
        return tableExists(META_SCHEMA, FRESH_INSTALL_TABLE)
                && Boolean.TRUE.equals(jdbcTemplate.queryForObject(FRESH_INSTALL_RECORDED, Boolean.class));
    }

    private boolean tableExists(final String tableName) {
        return tableExists(currentSchema(), tableName);
    }

    private boolean tableExists(final String schemaName, final String tableName) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(TABLE_EXISTS, Boolean.class, schemaName, tableName));
    }

    private String currentSchema() {
        return jdbcTemplate.queryForObject("select current_schema()", String.class);
    }
}
