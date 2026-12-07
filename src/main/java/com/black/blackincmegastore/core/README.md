# Core Package

The `core` package provides shared persistence, mapping, pagination, REST
response handling, logging, and password-hashing components used by feature
packages.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Shared pagination result model |
| `entity` | Common JPA identity, version, soft-delete, and audit fields |
| `exception` | Business-rule exception base type |
| `logging` | CDI logging interceptor and its binding annotation |
| `mapper` | Shared MapStruct interfaces and configuration |
| `repository` | Generic JPA CRUD, paging, locking, and restore operations |
| `rest` | API application root and standard JSON response model |
| `rest.exception` | Exception-to-HTTP response mapping |
| `rest.filter` | Successful JSON response wrapping |
| `security` | Jakarta Security BCrypt password hashing |
| `servlet` | JSON response for servlet-container error dispatches |

## Persistence conventions

`BaseEntity` supplies a generated `Long` identifier, optimistic-lock version,
soft-delete flag, and creation, update, and deletion timestamps. Its lifecycle
callbacks populate creation and update timestamps. Entities inherit these
fields, but each entity must declare the Hibernate soft-delete behavior it
needs; `BaseEntity` alone does not make `EntityManager.remove` a soft delete.

`BaseRepository<T>` implements common operations using the injected JPA
`EntityManager`. Subclasses provide the entity type and may add domain queries.
Paged queries use a zero-based page index and validate page and size. The
repository also supports pessimistic lookup for updates and a native `restore`
operation that expects a mapped table with `deleted`, `deleted_at`, and
`version` columns.

`BaseMapper` defines entity/DTO conversions. `MapStructConfig` selects Jakarta
CDI for generated mappers and ignores unmapped target properties. Request
mappings ignore entity identifiers and versions; feature mappers must also
exclude other server-controlled fields where required.

## Pagination

`PageResult<T>` contains `content`, zero-based `page`, requested `size`,
`totalElements`, and calculated `totalPages`. Use `PageResult.of(...)` to build
a result and `map(...)` to convert its content while preserving the page
metadata.

## REST response format

`RestApplication` roots JAX-RS resources at `/api/v1`. Successful JSON entities
are wrapped by `ApiResponseFilter` unless the entity is already an
`ApiResponse` or is an `InputStream`. The envelope contains:

```json
{
  "success": true,
  "status": 200,
  "message": null,
  "data": {},
  "errors": null,
  "timestamp": "2026-01-01T12:00:00Z"
}
```

Error handling is split by exception type:

| Failure | HTTP response |
| --- | --- |
| `BusinessException` | `409 Conflict` with the business message |
| Bean validation violation | `400 Bad Request` with sorted field-level details |
| Malformed JSON | `400 Bad Request` |
| `WebApplicationException` | Retains the exception's HTTP status |
| Unexpected exception | `500 Internal Server Error`; details are logged, not returned |

`ErrorPageServlet` applies the JSON error format to servlet-container error
dispatches at `/error`.

## Logging and password hashing

Methods or classes annotated with `@Loggable` are intercepted by
`LoggingInterceptor`. It records elapsed time and failures through SLF4J; it
does not log method arguments or return values.

`BCryptPasswordHash` implements Jakarta Security's `PasswordHash` contract
using Bouncy Castle BCrypt with version `2a`, a generated 16-byte salt, and
cost factor 10. Verification returns `false` for null or unrecognized hash
values.

## Usage notes

- Services own transaction boundaries; repository calls require an active
  persistence context as defined by the calling service.
- JPA soft-delete annotations and database constraints are entity- and
  migration-specific. Check a feature package's README before changing schema
  or deletion behavior.
- The core package has shared primitives, not authorization rules for each
  resource. Endpoint access remains subject to application and server security
  configuration.
