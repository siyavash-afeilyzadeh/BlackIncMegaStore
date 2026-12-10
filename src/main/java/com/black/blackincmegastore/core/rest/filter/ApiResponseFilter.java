package com.black.blackincmegastore.core.rest.filter;

import com.black.blackincmegastore.core.rest.ApiResponse;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;

import java.io.InputStream;

/**
 * Wraps successful JSON resource responses in the standard {@link ApiResponse}
 * envelope while leaving errors, streams, and already-wrapped responses intact.
 */
@Provider
public class ApiResponseFilter implements ContainerResponseFilter {

    @Override
    // Wraps eligible endpoint results in the standard API response envelope.
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        if (!shouldWrap(response)) {
            return;
        }
        response.setEntity(
                ApiResponse.ok(response.getStatusInfo(), response.getEntity()),
                response.getEntityAnnotations(),
                MediaType.APPLICATION_JSON_TYPE);
    }

    // Determines whether an HTTP response should use the standard envelope.
    private boolean shouldWrap(ContainerResponseContext response) {
        Object entity = response.getEntity();
        MediaType mediaType = response.getMediaType();
        return entity != null
                && !(entity instanceof ApiResponse)
                && !(entity instanceof InputStream)
                && response.getStatus() < 400
                && mediaType != null
                && MediaType.APPLICATION_JSON_TYPE.isCompatible(mediaType);
    }
}
