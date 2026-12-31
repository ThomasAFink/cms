package io.github.thomasa.refarchcms.backend.security;

import io.github.thomasa.refarchcms.backend.configuration.security.SecurityProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/// Utility bean for authentication related data.
@Component
@RequiredArgsConstructor
public class AuthUtils {

    public static final String NAME_UNAUTHENTICATED_USER = "unauthenticated";

    private final SecurityProperties securityProperties;

    /// Extracts the user name from the existing Spring Security Context via [SecurityContextHolder].
    ///
    /// @return the username or an "unauthenticated" if no [Authentication] exists
    public String getUsername() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            return (String) jwtAuth.getTokenAttributes().get(securityProperties.getUsernameClaim());
        } else if (authentication instanceof UsernamePasswordAuthenticationToken usernameAuth) {
            return usernameAuth.getName();
        } else {
            return NAME_UNAUTHENTICATED_USER;
        }
    }

    /// @return the Keycloak subject, or `unauthenticated` if no JWT is present
    public String getSubject() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject();
        }
        return NAME_UNAUTHENTICATED_USER;
    }

    public String getEmail() {
        return jwtClaim("email");
    }

    public String getDisplayName() {
        final String name = jwtClaim("name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        return getUsername();
    }

    public List<String> getRoles() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return List.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .toList();
    }

    private String jwtClaim(final String claim) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            return (String) jwtAuth.getTokenAttributes().get(claim);
        }
        return null;
    }

}
