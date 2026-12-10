package com.black.blackincmegastore.attachments.rest;

import com.black.blackincmegastore.attachments.dto.AttachmentContent;
import com.black.blackincmegastore.attachments.dto.AttachmentDto;
import com.black.blackincmegastore.attachments.dto.AttachmentRequest;
import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import com.black.blackincmegastore.attachments.service.AttachmentService;
import com.black.blackincmegastore.core.dto.PageResult;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Exposes REST endpoints for managing attachments and file content.
 */
@RequestScoped
@Path("/attachments")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AttachmentApi {

    // Service that handles attachment operations.
    @Inject
    private AttachmentService attachmentService;

    /**
     * Returns all attachments or filters them by owner.
     *
     * @param ownerType optional owning entity type
     * @param ownerId   optional owning entity identifier
     * @return matching attachments
     */
    @GET
    @PermitAll
    // Returns all attachments, optionally filtered by owner.
    public List<AttachmentDto> getAttachments(@QueryParam("ownerType") AttachmentOwnerType ownerType,
                                              @QueryParam("ownerId") Long ownerId) {
        if (ownerType == null || ownerId == null) {
            return attachmentService.findAll();
        }
        return attachmentService.findByOwner(ownerType, ownerId);
    }

    /**
     * Returns a paginated list of attachments.
     *
     * @param page zero-based page index
     * @param size maximum number of records per page
     * @return paginated attachment results
     */
    @GET
    @Path("/page")
    @PermitAll
    // Returns a page of attachments.
    public PageResult<AttachmentDto> getAttachmentsPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                                        @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return attachmentService.findAll(page, size);
    }

    /**
     * Retrieves an attachment by its identifier.
     *
     * @param id attachment identifier
     * @return attachment details
     */
    @GET
    @Path("/{id}")
    @PermitAll
    // Returns an attachment by its identifier.
    public AttachmentDto getAttachment(@PathParam("id") Long id) {
        return attachmentService.findById(id).orElseThrow(() -> notFound(id));
    }

    /**
     * Creates a new attachment record.
     *
     * @param request attachment creation data
     * @return created attachment response
     */
    @POST
    // Creates an attachment record from the validated request.
    public Response createAttachment(@NotNull @Valid AttachmentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(attachmentService.create(request))
                .build();
    }

    /**
     * Updates an existing attachment record.
     *
     * @param id      attachment identifier
     * @param request updated attachment data
     * @return updated attachment details
     */
    @PUT
    @Path("/{id}")
    // Updates the attachment with the supplied identifier.
    public AttachmentDto updateAttachment(@PathParam("id") Long id, @NotNull @Valid AttachmentRequest request) {
        return attachmentService.update(id, request).orElseThrow(() -> notFound(id));
    }

    /**
     * Soft-deletes an attachment record.
     *
     * @param id attachment identifier
     * @return empty response with HTTP 204 status
     */
    @DELETE
    @Path("/{id}")
    // Deletes the attachment with the supplied identifier.
    public Response deleteAttachment(@PathParam("id") Long id) {
        attachmentService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    /**
     * Uploads file content for an existing attachment.
     *
     * @param id          attachment identifier
     * @param contentType uploaded file MIME type
     * @param content     uploaded file stream
     * @return updated attachment details
     */
    @PUT
    @Path("/{id}/content")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed("attachment:file")
    // Stores file content for the specified attachment.
    public AttachmentDto uploadContent(@PathParam("id") Long id,
                                       @HeaderParam(HttpHeaders.CONTENT_TYPE) String contentType,
                                       InputStream content) {
        String type = contentType == null ? MediaType.APPLICATION_OCTET_STREAM : contentType;
        return attachmentService.uploadContent(id, content, type).orElseThrow(() -> notFound(id));
    }

    /**
     * Downloads the stored content of an attachment.
     *
     * @param id attachment identifier
     * @return file response with download headers
     */
    @GET
    @Path("/{id}/content")
    @Produces(MediaType.WILDCARD)
    @RolesAllowed("attachment:file")
    // Builds a download response for the stored attachment content.
    public Response downloadContent(@PathParam("id") Long id) {
        AttachmentContent content = attachmentService.findContent(id)
                .orElseThrow(() -> new NotFoundException("Attachment " + id + " has no file"));
        String fileName = URLEncoder.encode(content.fileName(), StandardCharsets.UTF_8).replace("+", "%20");
        return Response.ok(content.data(), content.contentType())
                .header(HttpHeaders.CONTENT_LENGTH, content.fileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .build();
    }

    // Creates a not-found exception for the requested attachment.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Attachment " + id + " not found");
    }
}
