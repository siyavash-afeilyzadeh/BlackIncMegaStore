package com.black.blackincmegastore.organization.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.OrganizationDto;
import com.black.blackincmegastore.organization.dto.OrganizationRequest;
import com.black.blackincmegastore.organization.service.BranchService;
import com.black.blackincmegastore.organization.service.OrganizationService;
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
 * Exposes HTTP endpoints for organization management and branch lookup.
 */

@RequestScoped
@Path("/organizations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrganizationApi {
    // Service used to manage organizations.
    @Inject
    private OrganizationService organizationService;
    // Service used to retrieve branches.
    @Inject
    private BranchService branchService;

    @GET
    // Returns all organizations.
    public List<OrganizationDto> getOrganizations() {
        return organizationService.findAll();
    }

    @GET
    @Path("/page")
    // Returns a page of organizations.
    public PageResult<OrganizationDto> getOrganizationsPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                                            @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return organizationService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    // Returns the organization with the specified identifier.
    public OrganizationDto getOrganization(@PathParam("id") Long id) {
        return organizationService.findById(id).orElseThrow(() -> notFound(id));
    }

    @GET
    @Path("/{id}/branches")
    // Returns branches belonging to the specified organization.
    public List<BranchDto> getOrganizationBranches(@PathParam("id") Long id) {
        organizationService.findById(id).orElseThrow(() -> notFound(id));
        return branchService.findByOrganization(id);
    }

    @POST
    // Creates an organization from the validated request.
    public Response createOrganization(@NotNull @Valid OrganizationRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(organizationService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the organization with the specified identifier.
    public OrganizationDto updateOrganization(@PathParam("id") Long id, @NotNull @Valid OrganizationRequest request) {
        return organizationService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/activate")
    // Activates the specified organization.
    public OrganizationDto activateOrganization(@PathParam("id") Long id) {
        return organizationService.activate(id).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/deactivate")
    // Deactivates the specified organization.
    public OrganizationDto deactivateOrganization(@PathParam("id") Long id) {
        return organizationService.deactivate(id).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes an organization that has no branches.
    public Response deleteOrganization(@PathParam("id") Long id) {
        organizationService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    // Creates a not-found exception for the specified resource identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Organization " + id + " not found");
    }
}
