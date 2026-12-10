package com.black.blackincmegastore.core.rest.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.core.rest.ApiResponse;
import jakarta.json.JsonException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Converts uncaught application exceptions into consistent JSON HTTP responses.
 *
 * <p>Business errors, malformed JSON, and JAX-RS exceptions retain their
 * appropriate status; unexpected exceptions are logged and returned as
 * internal-server errors.</p>
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    // Logger used to report unexpected request failures.
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionMapper.class);

    @Override
    // Maps a validation exception to a client error response.
    public Response toResponse(Exception exception) {
        if (exception instanceof BusinessException) {
            return ApiResponse.errorResponse(Response.Status.CONFLICT, exception.getMessage(), null);
        }
        if (exception instanceof JsonException) {
            return ApiResponse.errorResponse(Response.Status.BAD_REQUEST, "Malformed JSON: " + exception.getMessage(), null);
        }
        if (exception instanceof WebApplicationException webException) {
            Response response = webException.getResponse();
            if (response.hasEntity()) {
                return response;
            }
            return Response.fromResponse(response)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiResponse.error(response.getStatusInfo(), exception.getMessage(), null))
                    .build();
        }
        log.error("Unhandled exception", exception);
        return ApiResponse.errorResponse(Response.Status.INTERNAL_SERVER_ERROR, "Unexpected server error", null);
    }
}
