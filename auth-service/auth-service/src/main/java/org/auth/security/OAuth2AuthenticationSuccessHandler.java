package org.auth.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.auth.entity.User;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.NoCache;

import java.net.URI;

@ApplicationScoped
@Path("/auth")
public class OAuth2AuthenticationSuccessHandler {

    @Inject
    JwtTokenProvider tokenProvider;

    @Inject
    JsonWebToken jwt;  // Auto-injected from OIDC

    @GET
    @Path("/success")
    @NoCache
    public Response onAuthenticationSuccess() {
        // Generate custom JWT from OIDC token
        UserPrincipal principal = UserPrincipal.create((User) jwt);
        String token = tokenProvider.generateToken(principal);

        // Redirect to frontend with token (exact Spring behavior)
        String targetUrl = String.format("http://localhost:3000/oauth2/redirect?token=%s", token);

        return Response.status(Response.Status.FOUND)
                .location(URI.create(targetUrl))
                .build();
    }
}
