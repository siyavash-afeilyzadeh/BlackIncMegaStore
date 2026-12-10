package com.black.blackincmegastore.organization.cache;

public record CacheInvalidation(Region region, Long id) {
    public enum Region {
        ORGANIZATION,
        DEPARTMENT,
        ALL_DEPARTMENTS
    }
}
