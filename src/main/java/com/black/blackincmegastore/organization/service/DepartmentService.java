package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.dto.DepartmentRequest;
import com.black.blackincmegastore.organization.dto.EmployeeDto;

import java.util.List;
import java.util.Optional;

public interface DepartmentService extends BaseService<DepartmentRequest, DepartmentDto> {

    List<DepartmentDto> findByBranch(Long branchId);

    List<DepartmentDto> findByEmployee(Long userId);

    Optional<DepartmentDto> activate(Long id);

    Optional<DepartmentDto> deactivate(Long id);

    Optional<List<EmployeeDto>> findEmployees(Long departmentId);

    Optional<DepartmentDto> addEmployee(Long departmentId, Long userId);

    Optional<DepartmentDto> removeEmployee(Long departmentId, Long userId);
}
