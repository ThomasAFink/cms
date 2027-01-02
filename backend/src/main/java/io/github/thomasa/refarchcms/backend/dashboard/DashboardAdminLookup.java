package io.github.thomasa.refarchcms.backend.dashboard;

/// Reads CMS admin-role membership for the staff dashboard.
public interface DashboardAdminLookup {

    /// Returns whether at least one Keycloak user currently holds the CMS `admin` client role.
    boolean hasAdminUser();
}
