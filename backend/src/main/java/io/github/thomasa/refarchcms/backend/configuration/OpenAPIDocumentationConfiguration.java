package io.github.thomasa.refarchcms.backend.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class OpenAPIDocumentationConfiguration {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    private final OpenAPIProperties openAPIProperties;

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title(openAPIProperties.getName())
                        .description(openAPIProperties.getDescription())
                        .version(openAPIProperties.getVersion()))

                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    /// OpenAPI 3.0 cannot list null in an enum, so a pre-install null profile is documented without
    /// that enum.
    @Bean
    public OpenApiCustomizer nullableSetupProfileCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            removeNullProfileEnum(openApi.getComponents().getSchemas().get("SetupStatusResponseDTO"));
            removeNullProfileEnum(openApi.getComponents().getSchemas().get("DashboardResponseDTO"));
        };
    }

    private static void removeNullProfileEnum(final Schema<?> schema) {
        if (schema == null || schema.getProperties() == null) {
            return;
        }
        final Schema<?> profile = schema.getProperties().get("deploymentProfile");
        if (profile != null) {
            profile.setEnum(null);
        }
    }
}
