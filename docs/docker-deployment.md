# Docker Deployment

## Files and services

- [`Dockerfile`](../Dockerfile) builds the WAR with Maven and Java 25, then copies it into Apache TomEE 10.3.0 WebProfile as `ROOT.war`.
- [`compose.yaml`](../compose.yaml) defines `app` and `postgres`, and defines `redis` under the optional `cache` profile.
- [`compose.cache.yaml`](../compose.cache.yaml) adds a Redis-health dependency for `app` when the cache profile is selected.
- [`.dockerignore`](../.dockerignore) excludes `.env`, build output, IDE files, and the ignored root schema snapshot.
- [`.env.example`](../.env.example) contains local placeholders only.

## Prerequisites

Install Docker Desktop with Linux containers and Compose v2. Copy `.env.example` to `.env`, then replace the database user/password placeholders and confirm that `STORE_DB_NAME` matches the database name in `STORE_DB_URL`. The URL's hostname must be `postgres` for container-to-container access.

Do not copy `.env` into the image or share it in issue reports. Compose reads it for variable interpolation; only explicitly listed settings are passed to each service.

## Start the default workflow

```powershell
docker compose config
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

PostgreSQL becomes healthy before Compose starts the app. The PostgreSQL entrypoint creates the configured database on first initialization of its data volume. Application HTTP is published on loopback at `APP_PORT` (default `8080`); the app is deployed at the root context, with REST endpoints under `/api/v1`.

## Start with Redis caching

```powershell
docker compose -f compose.yaml -f compose.cache.yaml --profile cache config
docker compose -f compose.yaml -f compose.cache.yaml --profile cache up --build -d
```

The optional Redis service has a `redis-cli ping` health check. The overlay makes the application wait until Redis is healthy. Without the profile and overlay, the application can use persistence-backed cache misses while Redis is absent.

## Ports and network

Compose services share the private `app-network`. Inside the network, the application connects to `postgres:5432` and, when enabled, `redis:6379`. The published app, PostgreSQL, and Redis ports bind to `127.0.0.1`; host ports are configurable with `APP_PORT`, `POSTGRES_PORT`, and `REDIS_PORT`. TomEE management/shutdown ports are not published.

## Persistent data

| Compose volume | Container path | Data |
| --- | --- | --- |
| `postgres-data` | PostgreSQL data directory | Database files |
| `uploads-data` | `/var/lib/blackinc/uploads` | Uploaded attachment bytes |

The PostgreSQL named volume is initialized only when empty; changing `POSTGRES_DB`, user, or password later does not reinitialize an existing volume. Back up existing data before changing image versions or database settings. Attachments are stored separately from PostgreSQL.

## Stop and restart

```powershell
docker compose stop
docker compose start
docker compose down
```

These commands do not remove the named volumes. Do not add `--volumes` / `-v` to `down` unless permanent deletion of the database and uploaded files is intended and approved.

## Deployment considerations

The Compose configuration is a local development baseline, not a production hardening profile. It initializes PostgreSQL using the configured Compose user, which has elevated privileges in the official image. Production should provision and validate a least-privilege database identity, secrets delivery, TLS/network policy, resource limits, monitoring, and backup/restore operations. The application currently performs Hibernate schema updates during persistence startup; treat database changes as controlled deployments.

For preservation procedures, see [Backup and restore](backup-and-restore.md). For variables and resolution order, see [Configuration](configuration.md).
