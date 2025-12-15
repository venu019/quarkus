package org.auth.security;

import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.auth.entity.User;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Provider
public class JwtAuthenticationFilter implements ContainerRequestFilter {

    private static final Logger logger = Logger.getLogger(JwtAuthenticationFilter.class);

    @Inject
    JwtTokenProvider tokenProvider;

    @Inject
    CustomUserDetailsService userDetailsService;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        try {
            String jwt = getJwtFromRequest(requestContext);

            if (jwt != null && tokenProvider.validateToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromJWT(jwt);
                UserPrincipal userPrincipal = userDetailsService.loadUserById(userId);

                // Set user principal in security context (Quarkus CDI)
                requestContext.setProperty("userPrincipal", userPrincipal);

                logger.info("Authenticated user: " + userPrincipal.getEmail());
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication", ex);
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity(Map.of("error", "Invalid JWT token"))
                            .build()
            );
        }
    }

    private String getJwtFromRequest(ContainerRequestContext requestContext) {
        List<String> authHeaders = requestContext.getHeaders().get("Authorization");
        if (authHeaders != null && !authHeaders.isEmpty()) {
            String bearerToken = authHeaders.get(0);
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                return bearerToken.substring(7);
            }
        }
        return null;
    }
}
