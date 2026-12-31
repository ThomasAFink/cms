package io.github.thomasa.refarchcms.backend.userprofile;

import io.github.thomasa.refarchcms.backend.security.AuthUtils;
import io.github.thomasa.refarchcms.backend.security.Authorities;
import io.github.thomasa.refarchcms.backend.userprofile.dto.UserProfileResponseDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final AuthUtils authUtils;

    @Transactional
    public UserProfile syncCurrentUser() {
        final String subject = authUtils.getSubject();
        if (subject == null || AuthUtils.NAME_UNAUTHENTICATED_USER.equals(subject)) {
            return null;
        }

        final UserProfile profile = userProfileRepository.findByKeycloakSubject(subject).orElseGet(UserProfile::new);
        profile.setKeycloakSubject(subject);
        final String username = authUtils.getUsername();
        profile.setUsername(username == null || username.isBlank() ? subject : username);
        profile.setEmail(authUtils.getEmail());
        profile.setDisplayName(authUtils.getDisplayName());
        return userProfileRepository.save(profile);
    }

    @PreAuthorize(Authorities.PROFILE_READ)
    @Transactional
    public UserProfileResponseDTO getCurrentProfile() {
        return toDto(syncCurrentUser());
    }

    @PreAuthorize(Authorities.PROFILE_STAFF)
    @Transactional
    public UserProfileResponseDTO getCurrentStaffProfile() {
        return toDto(syncCurrentUser());
    }

    private UserProfileResponseDTO toDto(final UserProfile profile) {
        final List<String> roles = authUtils.getRoles();
        return new UserProfileResponseDTO(
                profile.getId(),
                profile.getKeycloakSubject(),
                profile.getUsername(),
                profile.getEmail(),
                profile.getDisplayName(),
                roles);
    }
}
