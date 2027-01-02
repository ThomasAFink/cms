package io.github.thomasa.refarchcms.backend.setup;

import io.github.thomasa.refarchcms.backend.dashboard.DashboardAdminLookup;
import java.util.ArrayList;
import java.util.List;

/// Records first-run Keycloak provisioning calls for setup tests.
public class RecordingKeycloakAdminClient implements KeycloakAdminClient, DashboardAdminLookup {

    private final List<Call> calls = new ArrayList<>();
    private final List<String> deletedSubjects = new ArrayList<>();
    private boolean adminExists = true;
    private boolean failAdminLookup;

    @Override
    public String createAdminUser(final String username, final String email, final String password) {
        calls.add(new Call(username, email, password));
        return username + "-setup-subject";
    }

    @Override
    public void deleteAdminUser(final String subject) {
        deletedSubjects.add(subject);
    }

    @Override
    public boolean hasAdminUser() {
        if (failAdminLookup) {
            throw new IllegalStateException("CMS admin lookup is unavailable");
        }
        return adminExists;
    }

    public void setAdminExists(final boolean adminExists) {
        this.adminExists = adminExists;
    }

    public void setFailAdminLookup(final boolean failAdminLookup) {
        this.failAdminLookup = failAdminLookup;
    }

    public void reset() {
        calls.clear();
        deletedSubjects.clear();
        adminExists = true;
        failAdminLookup = false;
    }

    public List<Call> calls() {
        return List.copyOf(calls);
    }

    public List<String> deletedSubjects() {
        return List.copyOf(deletedSubjects);
    }

    public record Call(String username, String email, String password) {
    }
}
