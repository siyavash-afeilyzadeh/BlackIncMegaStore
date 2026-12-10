package com.black.blackincmegastore.core.rest.exception;

import com.black.blackincmegastore.core.rest.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * Maps bean-validation failures to a {@code 400 Bad Request} response with a
 * sorted list of field-level validation messages.
 */
@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    // Maps a validation exception to a client error response.
    public Response toResponse(ConstraintViolationException exception) {
        return ApiResponse.errorResponse(Response.Status.BAD_REQUEST, "Validation failed", details(exception));
    }

    // Extracts and sorts field-level validation messages.
    private List<String> details(ConstraintViolationException exception) {
        return exception.getConstraintViolations().stream()
                .map(violation -> fieldName(violation) + ": " + violation.getMessage())
                .sorted()
                .toList();
    }

    // Returns the final property name in a validation path.
    private String fieldName(ConstraintViolation<?> violation) {
        String name = null;
        for (Path.Node node : violation.getPropertyPath()) {
            name = node.getName();
        }
        return name;
    }
}
