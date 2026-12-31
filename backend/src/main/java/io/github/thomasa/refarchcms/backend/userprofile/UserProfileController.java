package io.github.thomasa.refarchcms.backend.userprofile;

import io.github.thomasa.refarchcms.backend.configuration.OpenAPIDocumentationConfiguration;
import io.github.thomasa.refarchcms.backend.userprofile.dto.UserProfileResponseDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/profile", produces = MediaType.APPLICATION_JSON_VALUE)
@SecurityRequirement(name = OpenAPIDocumentationConfiguration.SECURITY_SCHEME_NAME)
public class UserProfileController {

    private final UserProfileService userProfileService;

    /// Returns the local CMS profile for the authenticated Keycloak subject.
    ///
    /// Requires the default role-based CMS authorities. The optional `keycloak-permissions` profile is
    /// not supported.
    @GetMapping
    public UserProfileResponseDTO getCurrentProfile() {
        return userProfileService.getCurrentProfile();
    }

    /// Returns the current profile for staff roles. Readers are rejected.
    ///
    /// Requires the default role-based CMS authorities. The optional `keycloak-permissions` profile is
    /// not supported.
    @GetMapping("/staff")
    public UserProfileResponseDTO getCurrentStaffProfile() {
        return userProfileService.getCurrentStaffProfile();
    }
}
