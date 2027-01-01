package io.github.thomasa.refarchcms.backend.setup;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.jdbc.core.JdbcTemplate;

/// Locks first-run setup when this process upgrades a CMS database that already had local profiles.
public class ExistingInstallMigrationStrategy implements FlywayMigrationStrategy {

    /* package */ static final String LOCK_TABLE = "existing_install_lock";

    private static final String TABLE_EXISTS = """
            select exists (
                select 1
                from information_schema.tables
                where table_schema = current_schema()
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
        rememberExistingInstall();
        flyway.migrate();
        if (tableExists(LOCK_TABLE)) {
            jdbcTemplate.update(MARK_INSTALLED);
        }
    }

    /// Records the upgrade before Flyway so a restart still locks setup if the process
    /// stops mid-upgrade.
    /* package */ void rememberExistingInstall() {
        if (tableExists("user_profile") && !tableExists("site_settings")) {
            jdbcTemplate.execute(CREATE_LOCK_TABLE);
            jdbcTemplate.update(RECORD_LOCK);
        }
    }

    private boolean tableExists(final String tableName) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(TABLE_EXISTS, Boolean.class, tableName));
    }
}
