package io.github.thomasa.refarchcms.backend.dashboard;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/// Runtime Keycloak client used only to read CMS admin-role membership.
@ConfigurationProperties(prefix = "cms.dashboard.keycloak")
@Data
public class DashboardKeycloakProperties {

    private String url;

    private String realm;

    /// CMS application client that owns the `admin` role.
    private String cmsClientId;

    /// Confidential client whose service account may read role membership.
    private String clientId;

    private String clientSecret;
}
