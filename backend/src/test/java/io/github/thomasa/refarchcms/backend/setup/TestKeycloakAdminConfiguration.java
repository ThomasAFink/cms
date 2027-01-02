package io.github.thomasa.refarchcms.backend.setup;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile("test")
public class TestKeycloakAdminConfiguration {

    @Bean
    RecordingKeycloakAdminClient keycloakAdminClient() {
        return new RecordingKeycloakAdminClient();
    }
}
