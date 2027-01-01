package io.github.thomasa.refarchcms.backend.setup;

/// Creates the first Keycloak admin during first-run setup.
public interface KeycloakAdminClient {

    /// Creates the user, sets the password, and assigns the CMS `admin` client role.
    ///
    /// @return the Keycloak subject of the created user
    String createAdminUser(String username, String email, String password);
}
