# Users Package

This package manages user accounts, roles, and user profiles. It provides
administrative REST endpoints for account and role operations, validates
requests, hashes passwords before storage, and persists the data through JPA.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Validated account, role, and profile requests and response records |
| `entity` | JPA entities for users, roles, profiles, and permissions |
| `exception` | Business errors for duplicate names, missing roles, and roles in use |
| `mapper` | MapStruct mappings between entities, requests, and response DTOs |
| `repository` | JPA persistence and user, role, and profile queries |
| `rest` | HTTP endpoints for user, profile, and role operations |
| `service` | User and role use-case contracts and implementations |
| `servlet` | Legacy servlet mapping at `/users.do` |

## Data model and requests

`User` stores a unique username, a BCrypt-hashed password, an enabled flag, a
set of roles, and an optional profile. `Role` stores a unique name and a set of
permissions. `Profile` stores a user's first and last names, phone number, birth
date, and address; each profile belongs to one user. `Permission` stores a
unique permission name. The user, role, profile, and permission entities
inherit identity, optimistic-locking, audit timestamps, and soft-delete support
from `BaseEntity`.

`UserRequest` requires a nonblank username of at most 60 characters and a
nonblank password of 8 to 72 characters. BCrypt accepts at most 72 password
bytes. The optional `enabled` value defaults to `true` for a new account; when
it is omitted during an update, the current status is retained. `roleIds`
contains the role identifiers to assign. On update, the service replaces the
user's role set with the supplied identifiers; an omitted or `null` set clears
the roles.

`RoleRequest` requires a nonblank role name of at most 50 characters.
`ProfileRequest` requires nonblank first and last names of at most 30
characters each. Phone number is limited to 12 characters, birth date must be
in the past, and address is limited to 100 characters. A profile can be
created or updated through its associated user; there is no separate profile
resource path.

`UserDto` exposes the account ID, username, enabled status, and role names. It
does not expose the password. `RoleDto` exposes the role ID and name.
`ProfileDto` includes the profile ID, owner user ID, and profile fields.

## HTTP API

The JAX-RS application is rooted at `/api/v1`. Both user and role resources are
restricted to callers with the `admin` role. Successful JSON responses use the
application's shared `ApiResponse` response format.

### Users and profiles

| Method | Path | Purpose | Access |
| --- | --- | --- | --- |
| `GET` | `/api/v1/users` | List users | `admin` |
| `GET` | `/api/v1/users/page?page=0&size=10` | Return a page of users; size is limited to 1-100 | `admin` |
| `GET` | `/api/v1/users/{id}` | Get one user | `admin` |
| `POST` | `/api/v1/users` | Create a user; returns `201 Created` | `admin` |
| `PUT` | `/api/v1/users/{id}` | Update a user | `admin` |
| `DELETE` | `/api/v1/users/{id}` | Soft-delete a user; returns `204 No Content` | `admin` |
| `GET` | `/api/v1/users/{id}/profile` | Get the user's profile | `admin` |
| `PUT` | `/api/v1/users/{id}/profile` | Create or update the user's profile | `admin` |

### Roles

| Method | Path | Purpose | Access |
| --- | --- | --- | --- |
| `GET` | `/api/v1/roles` | List roles | `admin` |
| `GET` | `/api/v1/roles/{id}` | Get one role | `admin` |
| `POST` | `/api/v1/roles` | Create a role; returns `201 Created` | `admin` |
| `PUT` | `/api/v1/roles/{id}` | Update a role | `admin` |
| `DELETE` | `/api/v1/roles/{id}` | Soft-delete a role; returns `204 No Content` | `admin` |

## Business rules and error responses

The services reject usernames and role names already used by another active
record. A role cannot be deleted while any user is assigned to it. User role
IDs are resolved during account creation and update; a missing role raises a
business error. Missing users, profiles, and roles requested by ID return
`404 Not Found`.

Business exceptions are converted by the shared exception mapper to
`409 Conflict`. Invalid request fields return `400 Bad Request`. The API does
not expose endpoints for managing permissions or assigning permissions to
roles; permissions are represented in the entity model only.

## Lifecycle and operational notes

1. Create roles with `POST /api/v1/roles` when needed.
2. Create an account with `POST /api/v1/users`; the service hashes its password
   and resolves the requested role IDs.
3. Use `PUT /api/v1/users/{id}/profile` to create or update profile details.
4. Update or soft-delete accounts and roles through their corresponding
   resource paths. A role assigned to a user cannot be deleted.

All four entity types use soft-delete mappings, and standard repository queries
exclude deleted records. Passwords are stored as BCrypt hashes and are never
included in `UserDto`. The package does not provide a password-change or
password-reset endpoint.
