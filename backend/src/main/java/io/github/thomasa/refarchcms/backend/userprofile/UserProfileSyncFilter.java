package io.github.thomasa.refarchcms.backend.userprofile;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;
import org.springframework.web.filter.OncePerRequestFilter;

/// Creates or updates the local CMS profile after a successful JWT login.
@Component
@RequiredArgsConstructor
@Slf4j
public class UserProfileSyncFilter extends OncePerRequestFilter {

    private final UserProfileService userProfileService;

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain)
            throws ServletException, IOException {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication && jwtAuthentication.isAuthenticated()) {
            try {
                userProfileService.syncCurrentUser();
            } catch (final DataAccessException | TransactionException exception) {
                log.warn("Could not synchronize the CMS profile for the current user", exception);
            }
        }
        filterChain.doFilter(request, response);
    }
}
