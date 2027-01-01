package io.github.thomasa.refarchcms.backend.setup;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "cms.setup.keycloak")
@Data
@Validated
public class KeycloakAdminProperties {

    @NotBlank private String url;

    @NotBlank private String realm;

    @NotBlank private String clientId;

    @NotBlank private String adminUsername;

    @NotBlank private String adminPassword;
}
