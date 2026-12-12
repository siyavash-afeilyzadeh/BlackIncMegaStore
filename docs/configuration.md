# Configuration

## Configuration sources

`EnvConfig` resolves database settings in this order: process environment, JVM system property, then a `.env` file. For the file fallback it checks `STORE_ENV_FILE` first; otherwise it searches ancestor paths from the loaded class location. The Docker Compose configuration supplies environment variables directly to the application container and does not copy `.env` into the image.

The project `.gitignore` excludes `.env`. Copy [`.env.example`](../.env.example) to `.env` for local use and replace its placeholders. Never commit the local file or paste its values into documentation, build arguments, or image layers.

## Variables

| Name | Consumer | Purpose |
| --- | --- | --- |
| `STORE_DB_URL` | `EnvConfig`, Hikari creator, database initializer | PostgreSQL JDBC URL. In Compose, the hostname must be `postgres`. |
| `STORE_DB_USER` | Hikari creator and database initializer; PostgreSQL service initialization | Database login name. Compose uses the same name to initialize PostgreSQL. |
| `STORE_DB_PASSWORD` | Hikari creator and database initializer; PostgreSQL service initialization | Local database password. |
| `STORE_DB_NAME` | PostgreSQL Compose service | Database created by the official PostgreSQL entrypoint. Keep it consistent with the database path in `STORE_DB_URL`. |
| `STORE_ENV_FILE` | `EnvConfig` | Optional explicit path to an environment file; accepted as environment variable or JVM system property. |
| `STORE_UPLOAD_DIR` | `FileStorage` | Attachment storage directory; system property takes precedence over environment variable. |
| `STORE_REDIS_HOST` | `RedisDtoCache` | Redis hostname; defaults to `localhost`. Compose sets it to `redis`. |
| `STORE_REDIS_PORT` | `RedisDtoCache` | Redis port; defaults to `6379`. Compose sets it to `6379`. |
| `APP_PORT` | Compose host port mapping | Host loopback port published for TomEE HTTP, default `8080`. |
| `POSTGRES_PORT` | Compose host port mapping | Optional loopback-only host port for PostgreSQL, default `5432`. |
| `REDIS_PORT` | Compose host port mapping | Optional loopback-only host port for Redis when its profile is enabled, default `6379`. |

The Compose setup binds the application, PostgreSQL, and optional Redis published ports to `127.0.0.1`; containers communicate over the Compose network. Do not use `localhost` for the database or Redis address from inside the app container.

## Database initialization

At TomEE datasource creation, `DatabaseInitializer` connects to the PostgreSQL `postgres` database using `STORE_DB_USER` and `STORE_DB_PASSWORD`. It creates the target database if it does not exist. In Compose, PostgreSQL initializes the configured `STORE_DB_NAME` before the app is started. The app account must still be able to connect to the `postgres` database and target database; if the target is absent, the code attempts database creation.

The Compose file initializes PostgreSQL with `STORE_DB_USER` as its initial `POSTGRES_USER`; the official PostgreSQL image grants that initial user elevated database privileges. This configuration is for local development. Production deployments should provision a distinct, appropriately scoped database identity and validate the application's database initialization/schema-update permissions.

## File storage

When `STORE_UPLOAD_DIR` is unset or blank, file storage falls back to `${user.home}/mft-store/uploads`. Compose sets it to `/var/lib/blackinc/uploads` and mounts the `uploads-data` named volume at that path. Back up this volume together with the database.

## Redis

Redis is optional. The application catches Redis operation failures and uses persistence-backed reads when a cache read fails. The default Compose workflow leaves the `redis` service disabled; the cache profile runs it and waits for its health check through `compose.cache.yaml`. The Compose profile configures the internal service address; `.env`'s `REDIS_PORT` controls only the optional host-side port mapping.
