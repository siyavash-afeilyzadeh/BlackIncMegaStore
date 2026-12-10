package com.black.blackincmegastore.organization.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.dto.DepartmentRequest;
import com.black.blackincmegastore.organization.dto.EmployeeDto;
import com.black.blackincmegastore.organization.entity.Department;
import com.black.blackincmegastore.users.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;
/**
 * Maps department entities and requests to response DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface DepartmentMapper extends BaseMapper<Department, DepartmentDto, DepartmentRequest> {

    @Override
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    // Maps a department and its branch details to a response DTO.
    DepartmentDto toDto(Department entity);

    @Override
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Maps request fields to a new department; the service sets its branch and status.
    Department toEntity(DepartmentRequest request);

    @Override
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Updates editable department fields while preserving service-managed relationships.
    void updateEntity(DepartmentRequest request, @MappingTarget Department entity);

    // Maps a user to the employee details exposed by the API.
    EmployeeDto toEmployeeDto(User user);

    // Maps a list of users to employee DTOs.
    List<EmployeeDto> toEmployeeDtoList(List<User> users);
}
