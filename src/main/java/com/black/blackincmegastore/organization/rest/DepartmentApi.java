package com.black.blackincmegastore.organization.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.dto.DepartmentRequest;
import com.black.blackincmegastore.organization.dto.EmployeeDto;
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
 * Exposes HTTP endpoints for department and employee membership operations.
 */

@RequestScoped
@Path("/departments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DepartmentApi {
    // Service used to retrieve branch departments.
    @Inject
    private DepartmentService departmentService;

    @GET
    // Returns departments, optionally filtered by branch.
    public List<DepartmentDto> getDepartments(@QueryParam("branchId") Long branchId,
                                              @QueryParam("userId") Long userId) {
        if (branchId != null) {
            return departmentService.findByBranch(branchId);
        }
        if (userId != null) {
            return departmentService.findByEmployee(userId);
        }
        return departmentService.findAll();
    }

    @GET
    @Path("/page")
    // Returns a page of departments.
    public PageResult<DepartmentDto> getDepartmentsPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                                        @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return departmentService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    // Returns the department with the specified identifier.
    public DepartmentDto getDepartment(@PathParam("id") Long id) {
        return departmentService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a department from the validated request.
    public Response createDepartment(@NotNull @Valid DepartmentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(departmentService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the department with the specified identifier.
    public DepartmentDto updateDepartment(@PathParam("id") Long id, @NotNull @Valid DepartmentRequest request) {
        return departmentService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/activate")
    // Activates the specified department.
    public DepartmentDto activateDepartment(@PathParam("id") Long id) {
        return departmentService.activate(id).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/deactivate")
    // Deactivates the specified department.
    public DepartmentDto deactivateDepartment(@PathParam("id") Long id) {
        return departmentService.deactivate(id).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes the specified department.
    public Response deleteDepartment(@PathParam("id") Long id) {
        departmentService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/employees")
    // Returns employees assigned to the specified department.
    public List<EmployeeDto> getEmployees(@PathParam("id") Long id) {
        return departmentService.findEmployees(id).orElseThrow(() -> notFound(id));
    }

    @PUT
    @Path("/{id}/employees/{userId}")
    // Adds an existing user to the department if not already assigned.
    public DepartmentDto addEmployee(@PathParam("id") Long id, @PathParam("userId") Long userId) {
        return departmentService.addEmployee(id, userId).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}/employees/{userId}")
    // Removes an existing user from the department.
    public DepartmentDto removeEmployee(@PathParam("id") Long id, @PathParam("userId") Long userId) {
        return departmentService.removeEmployee(id, userId).orElseThrow(() -> notFound(id));
    }

    // Creates a not-found exception for the specified resource identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Department " + id + " not found");
    }
}
