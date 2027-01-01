package io.github.thomasa.refarchcms.backend.publiccontent.dto;

import java.util.UUID;

/// Published page summary for the public read API. Pages land here later.
public record PublishedPageResponseDTO(UUID id, String slug, String title) {
}
