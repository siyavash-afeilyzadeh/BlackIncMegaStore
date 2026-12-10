package com.black.blackincmegastore.organization.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.BranchRequest;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.service.BranchService;
import com.black.blackincmegastore.organization.service.DepartmentService;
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
 * Exposes HTTP endpoints for branch management and organization lookup.
 */

@RequestScoped
@Path("/branches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BranchApi {
    // Service used to retrieve branches.
    @Inject
    private BranchService branchService;
    // Service used to retrieve branch departments.
    @Inject
    private DepartmentService departmentService;

    @GET
    // Returns all branches, optionally filtered by organization.
    public List<BranchDto> getBranches(@QueryParam("organizationId") Long organizationId) {
        if (organizationId == null) {
            return branchService.findAll();
        }
        return branchService.findByOrganization(organizationId);
    }

    @GET
    @Path("/page")
    // Returns a page of branches.
    public PageResult<BranchDto> getBranchesPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                                 @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return branchService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    // Returns the branch with the specified identifier.
    public BranchDto getBranch(@PathParam("id") Long id) {
        return branchService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a branch from the validated request.
    public Response createBranch(@NotNull @Valid BranchRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(branchService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the branch with the specified identifier.
    public BranchDto updateBranch(@PathParam("id") Long id, @NotNull @Valid BranchRequest request) {
        return branchService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/activate")
    // Activates the specified branch.
    public BranchDto activateBranch(@PathParam("id") Long id) {
        return branchService.activate(id).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/deactivate")
    // Deactivates the specified branch.
    public BranchDto deactivateBranch(@PathParam("id") Long id) {
        return branchService.deactivate(id).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes a branch that has no departments.
    public Response deleteBranch(@PathParam("id") Long id) {
        branchService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/departments")
    // Returns departments belonging to the specified branch.
    public List<DepartmentDto> getBranchDepartments(@PathParam("id") Long id) {
        branchService.findById(id).orElseThrow(() -> notFound(id));
        return departmentService.findByBranch(id);
    }

    // Creates a not-found exception for the specified resource identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Branch " + id + " not found");
    }
}
