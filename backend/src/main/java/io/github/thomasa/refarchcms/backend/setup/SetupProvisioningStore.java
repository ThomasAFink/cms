package io.github.thomasa.refarchcms.backend.setup;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/// Remembers the nonce for an in-progress first-run Keycloak admin so a retry can recover
/// that user.
@Component
@Profile("!test")
public class SetupProvisioningStore {

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    public SetupProvisioningStore(final DataSource dataSource, final PlatformTransactionManager transactionManager) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public String nonceFor(final String username) {
        final String key = username.toLowerCase(Locale.ROOT);
        return Objects.requireNonNull(transactionTemplate.execute(status -> persistNonce(key)));
    }

    private String persistNonce(final String username) {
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
