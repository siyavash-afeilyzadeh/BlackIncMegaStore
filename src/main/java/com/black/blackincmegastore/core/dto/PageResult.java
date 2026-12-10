package com.black.blackincmegastore.core.dto;

import java.util.List;
import java.util.function.Function;

/**
 * Represents one page of results together with its position and total-result
 * metadata.
 * <p>
 * The page index is zero-based. Use {@link #of(List, int, int, long)} to
 * calculate the total number of pages, or {@link #map(Function)} to transform
 * the content while retaining the same pagination metadata.
 */
public record PageResult<T>(
        List<T> content, // Page content.
        int page, // Zero-based page index.
        int size, // Maximum number of results in this page.
        long totalElements, // Total number of matching results.
        int totalPages) {

    /**
     * Creates a paginated result and calculates the total number of pages.
     */
    // Creates a page result and calculates its total page count.
    public static <T> PageResult<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return new PageResult<>(content, page, size, totalElements, totalPages);
    }

    /**
     * Converts the content elements while preserving pagination metadata.
     */
    // Transforms page content while preserving pagination metadata.
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(content.stream().map(mapper).toList(), page, size, totalElements, totalPages);
    }
}
