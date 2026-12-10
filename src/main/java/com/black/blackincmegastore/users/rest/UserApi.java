package com.black.blackincmegastore.users.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.users.dto.*;
import com.black.blackincmegastore.users.service.UserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes secured REST endpoints for user and profile management.
 */
@RequestScoped
@Path("/users")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserApi {
    // Service that performs user management operations.
    @Inject
    private UserService userService;

    @GET
    // Returns all users.
    public List<UserDto> getUsers() {
        return userService.findAll();
    }

    @GET
    @Path("/page")
    // Returns a page of users.
    public PageResult<UserDto> getUsersPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                            @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return userService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    // Returns the user with the specified identifier.
    public UserDto getUser(@PathParam("id") Long id) {
        return userService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a user from the validated request.
    public Response createUser(@NotNull @Valid UserRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(userService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the user with the specified identifier.
    public UserDto updateUser(@PathParam("id") Long id, @NotNull @Valid UserRequest request) {
        return userService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes the user with the specified identifier.
    public Response deleteUser(@PathParam("id") Long id) {
        userService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/profile")
    // Returns the profile associated with the specified user.
    public ProfileDto getProfile(@PathParam("id") Long id) {
        return userService.findProfile(id).orElseThrow(() -> notFound(id));
    }

    @PUT
    @Path("/{id}/profile")
    // Creates or updates the profile associated with the specified user.
    public ProfileDto saveProfile(@PathParam("id") Long id, @NotNull @Valid ProfileRequest request) {
        return userService.saveProfile(id, request).orElseThrow(() -> notFound(id));
    }



    // Creates a not-found exception for the specified identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("User " + id + " not found");
    }
}
