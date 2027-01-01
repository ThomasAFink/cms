package io.github.thomasa.refarchcms.backend.setup;

import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/// Remembers the nonce for an in-progress first-run Keycloak admin so a retry can recover
/// that user.
@Component
@Profile("!test")
public class SetupProvisioningStore {

    private final JdbcTemplate jdbcTemplate;

    public SetupProvisioningStore(final DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public String nonceFor(final String username) {
        final List<String> existing = findNonce(username);
        if (!existing.isEmpty()) {
            return existing.getFirst();
        }
        final String nonce = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "insert into setup_admin_provisioning (username, nonce) values (?, ?) on conflict (username) do nothing",
                username, nonce);
        return findNonce(username).getFirst();
    }

    private List<String> findNonce(final String username) {
        return jdbcTemplate.query(
                "select nonce from setup_admin_provisioning where username = ?",
                (resultSet, rowNumber) -> resultSet.getString("nonce"),
                username);
    }
}
