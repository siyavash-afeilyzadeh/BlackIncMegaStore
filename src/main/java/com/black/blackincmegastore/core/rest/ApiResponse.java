package com.black.blackincmegastore.core.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.Instant;
import java.util.List;

/**
 * Standard JSON envelope for successful and failed API responses.
 *
 * @param success whether the request completed successfully
 * @param status the HTTP status code
 * @param message an optional response message
 * @param data the successful response payload, if any
 * @param errors optional error details
 * @param timestamp the response creation time in ISO-8601 format
 */
public record ApiResponse(
        boolean success,
        int status,
        String message,
        Object data,
        List<String> errors,
        String timestamp) {

    public static ApiResponse ok(Response.StatusType status, Object data) {
        return new ApiResponse(true, status.getStatusCode(), null, data, null, Instant.now().toString());
    }

    public static ApiResponse error(Response.StatusType status, String message, List<String> errors) {
        return new ApiResponse(false, status.getStatusCode(), message, null, errors, Instant.now().toString());
    }

    public static Response errorResponse(Response.StatusType status, String message, List<String> errors) {
        return Response.status(status.getStatusCode())
                .type(MediaType.APPLICATION_JSON)
                .entity(error(status, message, errors))
                .build();
    }
}
