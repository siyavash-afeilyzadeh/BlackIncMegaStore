package com.black.blackincmegastore.organization.cache;
/**
 * Describes which cached organization data must be invalidated.
 */

public record CacheInvalidation(
        Region region, // Cache area affected by the invalidation.
        Long id // Identifier of the affected cache entry.
) {
    /** Identifies the cache entries affected by an invalidation event. */
    public enum Region {
        ORGANIZATION, // Organization DTO cache entry.
        DEPARTMENT, // One department DTO cache entry.
        ALL_DEPARTMENTS // All department DTO cache entries.
    }
}
