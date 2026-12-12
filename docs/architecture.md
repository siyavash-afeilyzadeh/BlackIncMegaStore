# Architecture

## Architectural style

BlackIncMegaStore is a **monolithic MVC application** delivered as one WAR. Feature code is organized by business domain inside a single Java application. The browser-based JSP views and the REST API are part of the same deployment and use the same services and persistence model.

```text
JSP / browser JavaScript
         │ HTTP / JSON
         ▼
JAX-RS resource classes (/api/v1)
         │ validate requests / map HTTP results
         ▼
CDI service classes (business operations and transactions)
         │
MapStruct mappers + JPA repositories / EntityManager
         │
Hibernate ORM + JTA ─── PostgreSQL

Organization/department DTO cache: Redis (best effort)
Attachment content: filesystem storage
```

## Component responsibilities

| Component | Responsibility |
| --- | --- |
| JSP pages and shared fragments | Render the interface and shared application shell. |
| CSS and JavaScript assets | Provide the design system, bilingual interface, API requests, and page interactions. |
| JAX-RS resources | Define HTTP paths and methods under `/api/v1`, bind request DTOs, and return response DTOs. |
| DTOs and Bean Validation | Define API request/response shapes and field constraints. |
| Services | Apply business rules, coordinate module operations, and define transactional workflows. |
| MapStruct mappers | Convert between DTOs and entities. |
| Repositories | Execute JPA persistence and domain queries through the container-managed `EntityManager`. |
| Entities | Define database mappings, relationships, enum storage, versioning, and soft-delete behavior. |
| Core REST support | Register the API root, wrap successful JSON responses, and map application exceptions to HTTP responses. |
| TomEE integration | Configure Hikari datasources, resolve database settings, and provide the JTA platform integration. |
| Redis cache | Cache selected organization and department DTO lookups; PostgreSQL remains the source of truth. |
| Attachment storage | Persist uploaded bytes on the filesystem and keep file metadata in PostgreSQL. |

## Request and persistence flow

1. Browser code calls a JAX-RS endpoint using the shared API utility.
2. The resource validates and passes a request DTO to a service.
3. The service applies business rules and coordinates repositories or other services inside its transaction boundary.
4. Repositories use the injected container-managed `EntityManager`; mappers convert the result to a response DTO.
5. The response filter wraps successful JSON in `ApiResponse`. Paged endpoints use `PageResult` with a zero-based page index.

`RestApplication` sets the API path to `/api/v1`. `ApiResponse` includes `success`, `status`, `message`, `data`, `errors`, and `timestamp`. `PageResult` includes `content`, `page`, `size`, `totalElements`, and `totalPages`.

## Package map

The Java source root is `src/main/java/com/black/blackincmegastore/`.

```text
com.black.blackincmegastore/
├── attachments/       dto, entity, exception, mapper, repository, rest, service, storage
├── config/            EntityManager producer
├── core/              dto, entity, exception, logging, mapper, repository,
│                      rest/exception, rest/filter, security, service
├── delivery/          dto, entity/enums, exception, mapper, repository, rest, service
├── financials/        dto by financial record type, entity/enums, exception,
│                      mapper, qualifier, repository, rest, service
├── integration/tomee/ datasource, environment, database and JTA integration
├── inventories/       dto, entity/enums, exception, mapper, repository, rest, service
├── orders/             dto, entity/enums, exception, mapper, repository, rest, service
├── organization/      cache, dto, entity/enums, exception, mapper, repository, rest, service
├── products/          dto, entity, exception, mapper, repository, rest, service
├── tickets/           dto, entity/enums, exception, mapper, repository, rest, service
└── users/             dto, entity, exception, mapper, repository, rest, service
```

Feature packages keep their REST, service, repository, mapper, DTO, and entity
types close to the business domain they implement. `service.impl` and
`entity.enums` subpackages group service implementations and stored enum types.

| Package | Implemented responsibilities |
| --- | --- |
| `attachments` | Attachment metadata, owner association, upload/download endpoints, and filesystem storage. |
| `config` | CDI producer for the `storePU` container-managed `EntityManager`. |
| `core` | Base entity and repository behavior, shared mappers, paging, API envelope/filter, exception mapping, logging, and BCrypt password hashing. |
| `delivery` | Couriers, deliveries, tracking lookup, and delivery lifecycle coordination. |
| `financials` | Banks, bank accounts, cashiers, typed payments, cheque lifecycle, balance posting, and transaction ledger. |
| `integration.tomee` | TomEE `DataSourceCreator`, environment configuration, PostgreSQL database existence check, and JTA platform. |
| `inventories` | Inventory records, inventory items, stock transaction validation, and low-stock queries. |
| `orders` | Orders and order items, total calculation, order state actions, and delivery coordination. |
| `organization` | Organizations, branches, departments, department membership, and organization DTO cache. `organization.cache` contains cache invalidation events and Redis integration. |
| `products` | Product categories, category hierarchy, products, and category association. |
| `tickets` | Tickets and append-only ticket messages. |
| `users` | Users, profiles, roles, permissions, password hashing service integration, and user-role associations. |

Most feature packages follow a `dto`, `entity`, `mapper`, `repository`, `rest`, and `service` structure, with `exception` and `entity.enums` packages where needed. Package-level documentation remains alongside the source; for example, [Core](../src/main/java/com/black/blackincmegastore/core/README.md), [Orders](../src/main/java/com/black/blackincmegastore/orders/README.md), and [Organization](../src/main/java/com/black/blackincmegastore/organization/README.md).

## Web application structure

`src/main/webapp/` contains `index.jsp` (dashboard), `people.jsp`, `organization.jsp`, `catalog.jsp`, `operations.jsp`, `finance.jsp`, `tickets.jsp`, `attachments.jsp`, and `courier-delivery.jsp`. Shared JSP fragments are under `WEB-INF/fragments/`. Shared API/i18n JavaScript, English/Persian dictionaries, CSS, and local font assets live under `assets/`.

The UI uses English LTR by default and supports Persian RTL through a shared translation utility. See the [frontend README](../src/main/webapp/README.md).

## Persistence and integrations

`config.EntityManagerProducer` exposes the `storePU` persistence context. TomEE resources `PostgresDS` and `PostgresNonJtaDS` are defined in `WEB-INF/resources.xml`; `HikariDataSourceCreator` is the TomEE resource creator. `persistence.xml` configures Hibernate, JTA integration, schema update, and the configured SQL load resource.

Redis is a cache integration for selected organization and department lookups. Attachment files are separate from relational persistence and require a persistent filesystem mount in a container deployment. Details are in [Database](database.md), [Configuration](configuration.md), and [Docker deployment](docker-deployment.md).
