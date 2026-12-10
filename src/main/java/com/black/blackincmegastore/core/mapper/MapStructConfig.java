package com.black.blackincmegastore.core.mapper;

import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * Shared MapStruct configuration for mappers that use Jakarta CDI and ignore
 * unmapped target properties.
 */
@MapperConfig(
        componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
/**
 * Provides shared MapStruct configuration for generated mappers.
 */
public interface MapStructConfig {
}
