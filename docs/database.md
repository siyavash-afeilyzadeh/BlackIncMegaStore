# Database and Persistence

## Persistence configuration

The persistence unit is `storePU` in [`src/main/resources/META-INF/persistence.xml`](../src/main/resources/META-INF/persistence.xml). It uses JTA, Hibernate ORM, TomEE's JTA platform integration, and the JNDI resources `PostgresDS` and `PostgresNonJtaDS` declared in [`WEB-INF/resources.xml`](../src/main/webapp/WEB-INF/resources.xml).

The current setting is `hibernate.hbm2ddl.auto=update`. The persistence unit declares `META-INF/sql/security.sql` through Jakarta Persistence's SQL load script property. Confirm when the configured Hibernate/Jakarta schema action applies that script, and review its repeatability and target database state before deployment.

`BaseEntity` supplies a generated identifier, optimistic-lock version, soft-delete flag, and audit timestamps. Feature entities define their own JPA relationships and soft-delete mappings. Enums are generally stored by name. The model uses JPA foreign keys, one-to-one/one-to-many/many-to-one associations, and join tables for many-to-many relationships.

## Domain tables

The principal entity/table groups are:

| Domain | Entity tables |
| --- | --- |
| Users | `users`, `profiles`, `roles`, `permissions`, `user_roles`, `role_permissions` |
| Organization | `organizations`, `branches`, `departments`, `department_employees` |
| Catalog | `product_categories`, `products` |
| Inventory | `inventories`, `inventory_items`, `inventory_transactions` |
| Orders | `orders`, `order_items` |
| Delivery | `couriers`, `deliveries` |
| Finance | `banks`, `bank_accounts`, `cashiers`, `payments`, `cash_payments`, `card_payments`, `cheque_payments`, `transactions` |
| Support | `tickets`, `ticket_messages` |
| Attachments | `attachments` |

`BaseEntity` columns are inherited by most domain entities; join tables do not inherit entity audit columns. The source mappings are authoritative for relationships and constraints. An ignored root-level `schema.sql` is not referenced by Maven or `persistence.xml` and is not automatically applied by the Docker build.

## Important relationships

- A profile has a one-to-one relationship with a user.
- Roles and permissions are many-to-many; users and roles are many-to-many.
- Organizations own branches; branches own departments; department membership links existing users.
- Product categories may have a parent category; products reference a category.
- Inventory items reference both an inventory and a product; inventory transactions reference an inventory item.
- Orders reference a customer/user and own order items; order items reference products. Orders may be coordinated with a delivery.
- Payments have joined subtype tables for cash, card, and cheque records. Financial transactions can reference a bank account or cashier.
- Tickets reference users; messages reference both a ticket and sender.
- Attachment ownership is represented by `ownerType` and `ownerId`, rather than a foreign key to each possible owner table.

## Amounts and quantities

Product prices, order totals, payment amounts, balances, and ledger transaction amounts are represented by `BigDecimal` columns. Inventory quantities use integer fields and are changed through inventory transaction operations. Monetary columns do not carry a currency code, so the database does not independently identify a currency per amount.

## Database initialization behavior

`DatabaseInitializer.ensureDatabaseExists()` is called by the TomEE `HikariDataSourceCreator` while creating a datasource. It connects to the PostgreSQL `postgres` database, checks whether the database named in `STORE_DB_URL` exists, and issues `CREATE DATABASE` if absent. The Docker Compose PostgreSQL service also initializes `STORE_DB_NAME` on first initialization of its data volume; keep that name aligned with the JDBC URL.

Hibernate `update` can alter schema on application startup. It is not a versioned migration system and does not replace explicit migration review, backups, or controlled rollout. The SQL load script is configured in persistence; verify its execution timing and whether it is safe to reapply before using it with an existing database.

## Operational safeguards

- Back up both PostgreSQL and attachment files before upgrades or schema changes.
- Test restore procedures using a separate database/volume before relying on them.
- Do not remove the Compose `postgres-data` volume as a routine restart step.
- Do not run the ignored `schema.sql` automatically; its provenance and compatibility must be confirmed separately.
- Keep the database network private and grant the application only the permissions needed for its configured initialization and Hibernate schema behavior.

See [Backup and restore](backup-and-restore.md) for data-preservation procedures.
