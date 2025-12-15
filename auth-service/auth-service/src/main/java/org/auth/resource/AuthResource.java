package org.auth.resource;

import jakarta.annotation.security.PermitAll;
import org.auth.dto.LoginRequest;
import org.auth.dto.LoginResponse;
import org.auth.dto.RegisterRequest;
import org.auth.dto.ResetPasswordRequest;
import org.auth.entity.User;
import org.auth.repository.UserRepository;
import org.auth.security.JwtTokenProvider;
import org.auth.security.UserPrincipal;
import org.auth.service.AuthService;
import org.auth.service.UserService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.security.Principal;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    JwtTokenProvider tokenProvider;

    @Inject
    AuthService authService;

    @Inject
    UserService userService;

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    UserRepository userRepository;

    @POST
    @Path("/forgot-password")
    public Response forgotPassword(@QueryParam("email") String email) {
        userService.generatePasswordResetToken(email);
        return Response.ok("Password reset instructions have been sent to your email.").build();
    }

    @POST
    @Path("/reset-password")
    public Response resetPassword(@Valid ResetPasswordRequest request) {
        boolean success = userService.resetPassword(request.getToken(), request.getNewPassword());
        if (success) {
            return Response.ok("Password has been changed successfully.").build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid or expired token.")
                    .build();
        }
    }

    @POST
    @Path("/register")
    @PermitAll
    public Response registerUser(@Valid RegisterRequest registerRequest) {
        authService.registerUser(registerRequest);
        return Response.ok("User registered successfully! Please proceed to login.").build();
    }

    @POST
    @Path("/login")
    public Response authenticateUser(@Valid LoginRequest loginRequest) {
        var authentication = authService.authenticateUser(loginRequest);
        String jwt = tokenProvider.generateToken((UserPrincipal) authentication);
        Principal userId = authentication.getPrincipal(); // adapt to your AuthService
        User userEntity = userRepository.findByEmail(loginRequest.getEmail());
        LoginResponse loginResponse = new LoginResponse(jwt, userEntity);
        return Response.ok(loginResponse).build();
    }

    @POST
    @Path("/mfa/initiate")
    public Response initiateMfaSetup() {
        String email = securityIdentity.getPrincipal().getName();
        String qrCodeUri = authService.initiateMfaSetup(email);
        return Response.ok(qrCodeUri).build();
    }

    @POST
    @Path("/mfa/finalize")
    public Response finalizeMfaSetup(@QueryParam("code") int code) {
        String email = securityIdentity.getPrincipal().getName();
        authService.finalizeMfaSetup(email, code);
        return Response.ok("MFA has been enabled successfully.").build();
    }
}
