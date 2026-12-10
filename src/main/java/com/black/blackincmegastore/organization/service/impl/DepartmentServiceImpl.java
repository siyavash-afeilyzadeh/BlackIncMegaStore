
package com.black.blackincmegastore.organization.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.cache.CacheInvalidation;
import com.black.blackincmegastore.organization.cache.DepartmentDtoLoader;
import com.black.blackincmegastore.organization.cache.RedisDtoCache;
import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.dto.DepartmentRequest;
import com.black.blackincmegastore.organization.dto.EmployeeDto;
import com.black.blackincmegastore.organization.entity.Branch;
import com.black.blackincmegastore.organization.entity.Department;
import com.black.blackincmegastore.organization.entity.enums.BranchStatus;
import com.black.blackincmegastore.organization.exception.BranchNotFoundException;
import com.black.blackincmegastore.organization.exception.DuplicateDepartmentCodeException;
import com.black.blackincmegastore.organization.exception.EmployeeNotFoundException;
import com.black.blackincmegastore.organization.exception.InactiveBranchException;
import com.black.blackincmegastore.organization.mapper.DepartmentMapper;
import com.black.blackincmegastore.organization.repository.BranchRepository;
import com.black.blackincmegastore.organization.repository.DepartmentRepository;
import com.black.blackincmegastore.organization.service.DepartmentService;
import com.black.blackincmegastore.users.entity.User;
import com.black.blackincmegastore.users.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
/**
 * Implements department management, employee membership, and cache invalidation.
 */

@ApplicationScoped
public class DepartmentServiceImpl implements DepartmentService {

    // Repository used to persist and query departments.
    @Inject
    private DepartmentRepository repository;

    // Repository used to resolve and count branches.
    @Inject
    private BranchRepository branchRepository;

    // Repository used to resolve employee accounts.
    @Inject
    private UserRepository userRepository;

    // Mapper used to convert departments to and from DTOs.
    @Inject
    private DepartmentMapper mapper;

    // Persistence-backed loader used when a department DTO is not cached.
    @Inject
    private DepartmentDtoLoader loader;

    // Redis cache used to read and write department DTOs.
    @Inject
    private RedisDtoCache cache;

    // Event source used to invalidate related cached DTOs.
    @Inject
    private Event<CacheInvalidation> cacheInvalidations;

    @Transactional
    @Override
    // Creates a department after checking its code and active branch.
    public DepartmentDto create(DepartmentRequest request) {
        checkCodeIsFree(request, null);
        Branch branch = loadActiveBranch(request.branchId());
        Department department = mapper.toEntity(request);
        department.setBranch(branch);
        return mapper.toDto(repository.save(department));
    }

    @Override
    // Finds a department DTO, using Redis when it is safe to do so.
    public Optional<DepartmentDto> findById(Long id) {
        if (cache.inTransaction()) {
            return loader.findById(id);
        }

        Optional<DepartmentDto> cached = cache.get(
                CacheInvalidation.Region.DEPARTMENT,
                id,
                DepartmentDto.class
        );

        if (cached.isPresent()) {
            return cached;
        }

        Optional<DepartmentDto> result = loader.findById(id);
        result.ifPresent(dto ->
                cache.put(CacheInvalidation.Region.DEPARTMENT, id, dto)
        );

        return result;
    }

    @Transactional
    @Override
    // Returns all active departments.
    public List<DepartmentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns a page of active departments.
    public PageResult<DepartmentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns departments belonging to the specified branch.
    public List<DepartmentDto> findByBranch(Long branchId) {
        return mapper.toDtoList(repository.findByBranchId(branchId));
    }

    @Transactional
    @Override
    // Returns departments assigned to the specified employee.
    public List<DepartmentDto> findByEmployee(Long userId) {
        return mapper.toDtoList(repository.findByEmployeeId(userId));
    }

    @Transactional
    @Override
    // Updates a department and invalidates its cached DTO.
    public Optional<DepartmentDto> update(Long id, DepartmentRequest request) {
        return repository.findById(id)
                .map(department -> {
                    checkCodeIsFree(request, id);
                    Branch branch = loadActiveBranch(request.branchId());
                    mapper.updateEntity(request, department);
                    department.setBranch(branch);
                    cacheInvalidations.fire(
                            new CacheInvalidation(CacheInvalidation.Region.DEPARTMENT, id)
                    );
                    return mapper.toDto(department);
                });
    }

    @Transactional
    @Override
    // Soft-deletes the specified department and invalidates its cache.
    public Optional<DepartmentDto> deleteById(Long id) {
        return repository.findById(id)
                .map(department -> {
                    DepartmentDto dto = mapper.toDto(department);
                    repository.delete(department);
                    cacheInvalidations.fire(
                            new CacheInvalidation(CacheInvalidation.Region.DEPARTMENT, id)
                    );
                    return dto;
                });
    }

    @Transactional
    @Override
    // Marks the department as active.
    public Optional<DepartmentDto> activate(Long id) {
        return repository.findById(id)
                .map(department -> {
                    department.activate();
                    cacheInvalidations.fire(
                            new CacheInvalidation(CacheInvalidation.Region.DEPARTMENT, id)
                    );
                    return mapper.toDto(department);
                });
    }

    @Transactional
    @Override
    // Marks the department as inactive.
    public Optional<DepartmentDto> deactivate(Long id) {
        return repository.findById(id)
                .map(department -> {
                    department.deactivate();
                    cacheInvalidations.fire(
                            new CacheInvalidation(CacheInvalidation.Region.DEPARTMENT, id)
                    );
                    return mapper.toDto(department);
                });
    }

    @Transactional
    @Override
    // Returns employee DTOs for the specified department.
    public Optional<List<EmployeeDto>> findEmployees(Long departmentId) {
        return repository.findById(departmentId)
                .map(department ->
                        mapper.toEmployeeDtoList(department.getEmployees())
                );
    }

    @Transactional
    @Override
    // Adds an existing user to the department if not already assigned.
    public Optional<DepartmentDto> addEmployee(Long departmentId, Long userId) {
        return repository.findById(departmentId)
                .map(department -> {
                    User employee = loadEmployee(userId);

                    if (!isEmployee(department, userId)) {
                        department.getEmployees().add(employee);
                    }

                    return mapper.toDto(department);
                });
    }

    @Transactional
    @Override
    // Removes an existing user from the department.
    public Optional<DepartmentDto> removeEmployee(Long departmentId, Long userId) {
        return repository.findById(departmentId)
                .map(department -> {
                    loadEmployee(userId);
                    department.getEmployees().removeIf(
                            user -> user.getId().equals(userId)
                    );
                    return mapper.toDto(department);
                });
    }

    // Rejects a department code already used in the same branch.
    private void checkCodeIsFree(DepartmentRequest request, Long currentId) {
        repository.findByBranchIdAndCode(request.branchId(), request.code())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateDepartmentCodeException(request.code());
                });
    }

    // Loads the branch and ensures it is active.
    private Branch loadActiveBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));

        if (branch.getStatus() != BranchStatus.ACTIVE) {
            throw new InactiveBranchException(branchId);
        }

        return branch;
    }

    // Loads the requested active employee or raises a business error.
    private User loadEmployee(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EmployeeNotFoundException(userId));
    }

    // Checks whether the user is already assigned to the department.
    private boolean isEmployee(Department department, Long userId) {
        return department.getEmployees().stream()
                .anyMatch(user -> user.getId().equals(userId));
    }
}
