package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.dto.DepartmentRequest;
import com.black.blackincmegastore.organization.dto.EmployeeDto;

import java.util.List;
import java.util.Optional;
/**
 * Defines business operations for departments and their employees.
 */

public interface DepartmentService extends BaseService<DepartmentRequest, DepartmentDto> {

    // Returns departments belonging to the specified branch.
    List<DepartmentDto> findByBranch(Long branchId);

    // Returns departments assigned to the specified employee.
    List<DepartmentDto> findByEmployee(Long userId);

    // Activates the department.
    Optional<DepartmentDto> activate(Long id);

    // Deactivates the department.
    Optional<DepartmentDto> deactivate(Long id);

    // Returns employee DTOs for the specified department.
    Optional<List<EmployeeDto>> findEmployees(Long departmentId);

    // Adds an existing user to the department if not already assigned.
    Optional<DepartmentDto> addEmployee(Long departmentId, Long userId);

    // Removes an existing user from the department.
    Optional<DepartmentDto> removeEmployee(Long departmentId, Long userId);
}
