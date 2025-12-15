package org.auth.resource;

import org.auth.dto.KycRequest;
import org.auth.dto.UserDetailsRequest;
import org.auth.dto.UserDto;
import org.auth.entity.User;
import org.auth.service.UserService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/user")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserService userService;

    @Inject
    SecurityIdentity securityIdentity;

    @PUT
    @Path("/details")
    public Response updateUserDetails(@Valid UserDetailsRequest userDetailsRequest) {
        Long currentUserId = getCurrentUserId();
        userService.updateUserDetails(currentUserId, userDetailsRequest);
        return Response.ok("User details have been updated successfully.").build();
    }

    @PUT
    @Path("/kyc")
    public Response completeKyc(@Valid KycRequest kycRequest) {
        Long currentUserId = getCurrentUserId();
        userService.completeKyc(currentUserId, kycRequest);
        return Response.ok("KYC information has been submitted successfully.").build();
    }

    @GET
    @Path("/me")
    public Response getCurrentUser() {
        Long currentUserId = getCurrentUserId();
        User user = userService.findUserById(currentUserId);
        return Response.ok(user).build();
    }

    @GET
    @Path("/all")
    public Response getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return Response.ok(users).build();
    }

    @POST
    @Path("/by-ids")
    public Response getUsersByIds(List<Long> userIds) {
        List<User> users = userService.getUsersByIds(userIds);
        return Response.ok(users).build();
    }

    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") Long id) {
        User user = userService.findUserById(id);
        if (user != null) {
            return Response.ok(user).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    private Long getCurrentUserId() {
        // Assuming principal name is the email, adjust if you store ID in a claim instead
        String email = securityIdentity.getPrincipal().getName();
        User user = userService.findByEmail(email);
        return user.getId();
    }
}
