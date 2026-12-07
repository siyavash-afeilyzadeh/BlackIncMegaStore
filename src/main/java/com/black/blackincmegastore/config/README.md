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

The resource file uses these names as placeholders. A local `.env` file is not
loaded automatically by TomEE or IntelliJ; configure the variables in the
server run configuration or the process environment. Keep real credentials out
of source control.

## Schema lifecycle warning

The current persistence unit sets `hibernate.hbm2ddl.auto` to `create-drop`.
Hibernate recreates the schema during startup and drops it when the persistence
unit shuts down. This is suitable only for disposable local data. Use a
versioned schema migration strategy and a non-destructive Hibernate setting
before deploying with persistent data.
