
package com.black.blackincmegastore.products.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;
import com.black.blackincmegastore.products.service.ProductCategoryService;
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
 * Exposes HTTP endpoints for product category operations.
 */

@RequestScoped
@Path("/products/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class ProductCategoryApi {

    // Service used to manage product categories.
    @Inject
    private ProductCategoryService productCategoryService;

    @GET
    // Returns all product categories.
    public List<ProductCategoryDto> getProductCategories() {
        return productCategoryService.findAll();
    }

    @GET
    @Path("/page")
    // Returns a page of product categories.
    public PageResult<ProductCategoryDto> getProductCategoriesPage(
            @QueryParam("page")
            @DefaultValue("0")
            @Min(0)
            int page,

            @QueryParam("size")
            @DefaultValue("10")
            @Min(1)
            @Max(100)
            int size
    ) {
        return productCategoryService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    // Returns a category by its identifier.
    public ProductCategoryDto getProductCategory(
            @PathParam("id") long id
    ) {
        return productCategoryService.findById(id)
                .orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a category from the validated request.
    public Response createProductCategory(
            @NotNull @Valid ProductCategoryRequest request
    ) {
        return Response
                .status(Response.Status.CREATED)
                .entity(productCategoryService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the category with the specified identifier.
    public ProductCategoryDto updateProductCategory(
            @PathParam("id") long id,
            @NotNull @Valid ProductCategoryRequest request
    ) {
        return productCategoryService.update(id, request)
                .orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes the category when it has no products or child categories.
    public Response deleteProductCategory(
            @PathParam("id") long id
    ) {
        productCategoryService.deleteById(id)
                .orElseThrow(() -> notFound(id));

        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/sub-categories")
    // Returns the direct child categories of the specified category.
    public List<ProductCategoryDto> getSubCategories(
            @PathParam("id") long id
    ) {
        productCategoryService.findById(id)
                .orElseThrow(() -> notFound(id));

        return productCategoryService.findSubCategories(id);
    }

    // Creates a not-found exception for the specified identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException(
                "product category " + id + " not found"
        );
    }
}
