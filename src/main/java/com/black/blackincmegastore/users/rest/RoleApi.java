package com.black.blackincmegastore.users.rest;

import com.black.blackincmegastore.users.dto.RoleDto;
import com.black.blackincmegastore.users.dto.RoleRequest;
import com.black.blackincmegastore.users.service.RoleService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;


/**
 * Exposes secured REST endpoints for role management.
 */
@RequestScoped
@Path("/roles")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoleApi {

    // Service that performs role management operations.
    @Inject
    private RoleService roleService;

    @GET
    // Returns all roles.
    public List<RoleDto> getRoles(){
        return roleService.findAll();

    }

    @GET
    @Path("/{id}")
    // Returns the role with the specified identifier.
    public RoleDto getRole(@PathParam("id") Long id) {
        return roleService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a role from the validated request.
    public Response createRole(@NotNull @Valid RoleRequest request){
        return Response
                .status(Response.Status.CREATED)
                .entity(roleService.create(request))
                .build();

    }

    @PUT
    @Path("/{id}")
    // Updates the role with the specified identifier.
    public RoleDto updateRole(@PathParam("id") Long id, @NotNull @Valid RoleRequest request) {
        return roleService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes the role with the specified identifier.
    public Response deleteRole(@PathParam("id") Long id) {
        roleService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }


    // Creates a not-found exception for the specified identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Role " + id + " not found");
    }
}
