# Security Architecture

## Password handling

`core.security.BCryptPasswordHash` implements Jakarta Security's `PasswordHash` contract with BCrypt. User services store password hashes rather than plaintext passwords. Password values must never be included in logs, screenshots, support tickets, or documentation.

## REST access annotations

Selected JAX-RS resources use Jakarta Security annotations. For example:

- User and role administration resources declare `@RolesAllowed("admin")`.
- Inventory resources distinguish administrative operations from methods marked `@PermitAll`.
- Attachment metadata operations use an administrative role, while file content routes use `@RolesAllowed("attachment:file")`; selected metadata reads are marked `@PermitAll`.
- Ticket list/detail reads and ticket-message listing include `@PermitAll` annotations.

Annotations express intended access policy but do not by themselves prove that a deployed server authenticates requests or enforces roles. The checked-in `WEB-INF/web.xml` defines an error page and does not declare a login mechanism or identity store. Effective authorization must be configured and verified in the TomEE runtime before exposing protected data or operations.

## Secrets and configuration

- Keep `.env` local; `.gitignore` excludes it and `.env.example` contains placeholders.
- Do not pass secrets as Docker build arguments or embed them in image layers.
- Compose environment values can be inspected by Docker administrators. Use the organization's approved secret delivery and host access controls for shared or production environments.
- The local Compose PostgreSQL setup initializes `STORE_DB_USER` as the official image's initial database user, which has elevated privileges. It is a development convenience, not a production least-privilege role design.
- The datasource initializer checks the configured database and may issue `CREATE DATABASE` if it is absent. Pre-provision the target database and evaluate database/schema permissions for the deployment environment.

## Network, files, and operations

Compose publishes application and optional database/cache ports on loopback and keeps service-to-service traffic on its private network. Production deployments should define their own ingress, TLS, network segmentation, and monitoring controls.

Attachment bytes are filesystem data. Restrict access to the upload volume and include it in protected backup/restore procedures. Database backups alone do not preserve attachment content.

## Vulnerability reporting

Do not publish credentials, personal data, or exploit details in a public issue. Use GitHub's private vulnerability reporting/Security Advisories if enabled for the repository. Otherwise, contact the repository owner privately through their published GitHub profile and include only the information needed to investigate.
