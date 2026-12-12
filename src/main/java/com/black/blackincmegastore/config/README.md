# Configuration Package

This package contains CDI configuration that provides persistence resources to
the application.

## Package contents

| Class | Responsibility |
| --- | --- |
| `EntityManagerProducer` | Exposes the container-managed `EntityManager` for the `storePU` persistence unit |

## Entity manager

`EntityManagerProducer` declares an `EntityManager` field with
`@PersistenceContext(unitName = "storePU")` and exposes it through CDI with
`@Produces`. Repositories inject this container-managed instance. Application
code should not create or close the entity manager itself.

The persistence unit is declared in
`src/main/resources/META-INF/persistence.xml`. It uses JTA and refers to the
TomEE resources `PostgresDS` and `PostgresNonJtaDS`, configured in
`src/main/webapp/WEB-INF/resources.xml`.

## TomEE database configuration

The TomEE process must receive these environment variables:

| Variable | Purpose |
| --- | --- |
| `STORE_DB_URL` | PostgreSQL JDBC URL |
| `STORE_DB_USER` | Database user |
| `STORE_DB_PASSWORD` | Database password |

`HikariDataSourceCreator` reads these values through `EnvConfig`, in this
order: process environment, JVM system property, then a `.env` file. The file
path may be selected with `STORE_ENV_FILE`; otherwise `EnvConfig` searches
ancestor directories from its loaded class location. For containers and
managed server deployments, provide the values to the TomEE process environment
directly. Keep real credentials out of source control.

## Schema lifecycle warning

The current persistence unit sets `hibernate.hbm2ddl.auto` to `update` and
configures `META-INF/sql/security.sql` as a SQL load script. Schema updates are
not a versioned migration strategy. Review SQL-load repeatability and back up
existing data before deploying schema or configuration changes.

`DatabaseInitializer`, called during TomEE datasource creation, checks for the
database named in `STORE_DB_URL` and attempts to create it when absent. The
application's configured database user must be able to connect to PostgreSQL's
`postgres` database; if the target database is absent, the initializer also
requires database-creation privileges. Docker Compose provisions the configured
database through PostgreSQL's `POSTGRES_DB` initialization setting.
