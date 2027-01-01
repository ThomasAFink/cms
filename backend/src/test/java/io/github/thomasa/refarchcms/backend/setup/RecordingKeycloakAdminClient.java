package io.github.thomasa.refarchcms.backend.setup;

import java.util.ArrayList;
import java.util.List;

/// Records first-run Keycloak provisioning calls for setup tests.
public class RecordingKeycloakAdminClient implements KeycloakAdminClient {

    private final List<Call> calls = new ArrayList<>();

    @Override
    public String createAdminUser(final String username, final String email, final String password) {
        calls.add(new Call(username, email, password));
        return username + "-setup-subject";
    }

    public void reset() {
        calls.clear();
    }

    public List<Call> calls() {
        return List.copyOf(calls);
    }

    public record Call(String username, String email, String password) {
    }
}
