package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.DepartmentStatus;

public record DepartmentDto(
        Long id,
        Long branchId,
        String branchName,
        String name,
        String code,
        String description,
        DepartmentStatus status) {
}
