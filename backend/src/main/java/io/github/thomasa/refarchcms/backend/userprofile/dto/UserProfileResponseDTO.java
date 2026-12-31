package io.github.thomasa.refarchcms.backend.userprofile.dto;

import java.util.List;
import java.util.UUID;

public record UserProfileResponseDTO(UUID id, String subject, String username, String email, String displayName, List<String> roles) {
    public UserProfileResponseDTO {
        roles = List.copyOf(roles);
    }
}
