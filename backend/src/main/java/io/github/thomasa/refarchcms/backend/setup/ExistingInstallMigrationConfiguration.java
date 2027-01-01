package io.github.thomasa.refarchcms.backend.setup;

import javax.sql.DataSource;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/// Registers the upgrade lock that runs around Flyway migrations.
@Configuration
public class ExistingInstallMigrationConfiguration {

    @Bean
    /* package */ FlywayMigrationStrategy flywayMigrationStrategy(final DataSource dataSource) {
        return new ExistingInstallMigrationStrategy(dataSource);
    }
}
