# Organization Package

This package manages organizations, their branches, departments, and department
employees. It provides REST endpoints backed by JPA repositories and
transactional services. Organization and department DTO lookups also use a
Redis cache.

## Package structure

| Package | Responsibility |
| --- | --- |
| `cache` | Redis DTO cache, cache invalidation events, and department DTO loader |
| `dto` | Validated organization, branch, and department requests and response records |
| `entity` | JPA entities for organizations, branches, and departments |
| `entity.enums` | Organization, branch, and department lifecycle statuses |
| `exception` | Business errors for duplicate values, missing records, inactive parents, and blocked deletion |
| `mapper` | MapStruct mappings between entities, requests, and response DTOs |
| `repository` | JPA queries for organizations, branches, departments, and employees |
| `rest` | HTTP resources for organizations, branches, departments, and employees |
| `service` | Organization, branch, and department use-case contracts and implementations |

## Data model

`Organization` stores its name, registration number, contact details,
establishment date, and status. An organization can have multiple branches.
`Branch` stores its organization, name, branch code, contact details, opening
date, address, and status. A branch can have multiple departments.
`Department` stores its branch, name, branch-scoped code, optional description,
status, and assigned users. Department employees are users from the `users`
package, linked through the `department_employees` join table.

All three entities inherit identity, optimistic-locking, audit timestamps, and
soft-delete support from `BaseEntity`. Their status values are separate from
soft deletion:

- Organization: `ACTIVE`, `INACTIVE`, `SUSPENDED`
- Branch: `ACTIVE`, `INACTIVE`, `CLOSED`
- Department: `ACTIVE`, `INACTIVE`

## Requests and validation

`OrganizationRequest` requires a nonblank name (maximum 150 characters), a
nonblank registration number (maximum 50), and a valid nonblank email (maximum
100). Website is optional (maximum 100), and the optional establishment date
cannot be in the future.

`BranchRequest` requires a positive organization ID, nonblank name (maximum
150), nonblank branch code (maximum 50), valid nonblank email (maximum 100),
and nonblank address (maximum 150). Phone number and website are optional and
limited to 20 and 100 characters respectively. Opening date is optional.

`DepartmentRequest` requires a positive branch ID, nonblank name (maximum
150), and nonblank code (maximum 50). Description is optional and limited to
500 characters.

DTOs return parent identifiers and names where applicable. `EmployeeDto`
exposes only the user ID and username for department membership.

## Business rules

Registration numbers, branch codes, and department codes are checked for
duplicates by the services. Branch codes are checked across branches;
department codes are checked within the selected branch. These checks are
application-level checks and the entities do not declare matching unique
database constraints, so concurrent requests can still race.

Branches can only be created or moved to an active organization. Departments
can only be created or moved to an active branch. An organization cannot be
deleted while it has branches, and a branch cannot be deleted while it has
departments. Departments can be soft-deleted directly.

Department membership operations require an existing user. Adding an employee
who is already assigned leaves the membership unchanged. Removing an employee
also verifies that the user exists before attempting removal.

## HTTP API

The JAX-RS application is rooted at `/api/v1`. Successful JSON responses use
the shared `ApiResponse` response format. These resources do not declare
organization-specific security annotations; effective access depends on the
application and TomEE security configuration.

### Organizations

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/organizations` | List organizations |
| `GET` | `/api/v1/organizations/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/organizations/{id}` | Get one organization |
| `GET` | `/api/v1/organizations/{id}/branches` | List branches belonging to an organization |
| `POST` | `/api/v1/organizations` | Create an organization; returns `201 Created` |
| `PUT` | `/api/v1/organizations/{id}` | Update an organization |
| `POST` | `/api/v1/organizations/{id}/activate` | Set organization status to `ACTIVE` |
| `POST` | `/api/v1/organizations/{id}/deactivate` | Set organization status to `INACTIVE` |
| `DELETE` | `/api/v1/organizations/{id}` | Delete an organization with no branches |

### Branches

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/branches?organizationId={id}` | List branches, optionally filtered by organization |
| `GET` | `/api/v1/branches/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/branches/{id}` | Get one branch |
| `GET` | `/api/v1/branches/{id}/departments` | List departments belonging to a branch |
| `POST` | `/api/v1/branches` | Create a branch; returns `201 Created` |
| `PUT` | `/api/v1/branches/{id}` | Update a branch |
| `POST` | `/api/v1/branches/{id}/activate` | Set branch status to `ACTIVE` |
| `POST` | `/api/v1/branches/{id}/deactivate` | Set branch status to `INACTIVE` |
| `DELETE` | `/api/v1/branches/{id}` | Delete a branch with no departments |

### Departments and employees

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/departments?branchId={id}` | List departments, optionally filtered by branch |
| `GET` | `/api/v1/departments?userId={id}` | List departments assigned to a user |
| `GET` | `/api/v1/departments/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/departments/{id}` | Get one department |
| `GET` | `/api/v1/departments/{id}/employees` | List assigned employees |
| `POST` | `/api/v1/departments` | Create a department; returns `201 Created` |
| `PUT` | `/api/v1/departments/{id}` | Update a department |
| `POST` | `/api/v1/departments/{id}/activate` | Set department status to `ACTIVE` |
| `POST` | `/api/v1/departments/{id}/deactivate` | Set department status to `INACTIVE` |
| `PUT` | `/api/v1/departments/{id}/employees/{userId}` | Assign a user to a department |
| `DELETE` | `/api/v1/departments/{id}/employees/{userId}` | Remove a user from a department |
| `DELETE` | `/api/v1/departments/{id}` | Soft-delete a department |

If both `branchId` and `userId` are supplied to the department list endpoint,
the branch filter takes precedence. Missing resource IDs return `404 Not Found`.
Validation errors return `400 Bad Request`; business-rule failures are mapped
to `409 Conflict` by the shared exception mapper.

## Redis DTO cache

`RedisDtoCache` caches organization and department DTOs by ID under the
`mft-store:cache:` key prefix. Entries expire after 300 seconds. The Redis host
and port come from the `STORE_REDIS_HOST` and `STORE_REDIS_PORT` system
properties or environment variables; defaults are `localhost` and `6379`.
Department lookups bypass Redis inside a transaction, and organization
lookups use the database while a transaction is active.

Organization update, delete, activate, and deactivate operations invalidate
the organization entry after a successful transaction. Department update,
delete, activate, and deactivate operations invalidate the department entry
after commit. Updating a branch clears all cached department DTOs because the
DTO includes the branch name. Cache read, write, and invalidation failures are
logged and do not replace the database result with a cache error. At startup,
the cache clears keys under its prefix.

The cache is an optimization, not the source of truth. It uses Redis keys and
a fixed TTL; it does not provide distributed locking or version-aware cache
entries.
