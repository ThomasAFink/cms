package io.github.thomasa.refarchcms.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@SuppressWarnings("PMD.UseUtilityClass")
public class RefarchCmsApplication {
    /* package */ static void main(final String... args) {
        SpringApplication.run(RefarchCmsApplication.class, args);
    }
}
