package io.github.thomasa.refarchcms.backend;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OpenApiSpecTest {

    @Test
    void givenCommittedSpec_thenContainCmsPaths() throws Exception {
        final String spec = Files.readString(Path.of("api-spec/refarch-cms-backend.yaml"));

        assertThat(spec)
                .contains("title: refarch-cms-backend")
                .contains("  /dashboard:")
                .contains("  /profile:")
                .contains("  /profile/staff:")
                .contains("  /public/pages:")
                .contains("  /public/setup:")
                .contains("DashboardResponseDTO")
                .contains("PublishedPageResponseDTO")
                .contains("SetupStatusResponseDTO")
                .contains("UserProfileResponseDTO");
    }
}
