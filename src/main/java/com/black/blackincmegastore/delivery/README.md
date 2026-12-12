# Courier & Delivery Package

This package manages courier records, delivery records, tracking, and delivery
status changes. It does not integrate with an external shipping provider.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Validated courier and delivery requests and response records |
| `entity` | Courier and delivery JPA entities |
| `entity.enums` | Delivery lifecycle statuses |
| `exception` | Courier and delivery business errors |
| `mapper` | MapStruct mappings between entities and API models |
| `repository` | JPA CRUD and courier/tracking queries |
| `rest` | Courier and delivery HTTP resources |
| `service` | Courier and delivery use-case contracts and implementations |

The management page is `src/main/webapp/courier-delivery.jsp`. It provides
courier and delivery forms, courier filtering, pagination, status display, and
status actions. The page consumes the REST API and displays API error messages.

## Data model and request control

`Courier` stores a name, phone number, optional email address, and vehicle
description. It inherits identity, optimistic-lock version, audit timestamps,
and the soft-delete flag from `BaseEntity`. Courier queries filter out
soft-deleted records.

`Delivery` stores an address, tracking number, optional note, current status,
dispatch and receipt timestamps, and an optional courier. An order may own one
delivery; the delivery-to-courier relationship is many-to-one and lazy-loaded.
Both entities use Hibernate soft-delete mappings.

`CourierRequest` accepts a nonblank name (maximum 50 characters), phone number
(maximum 15), optional valid email (maximum 254), and nonblank vehicle type
(maximum 200). `DeliveryRequest` accepts only:

- `address`: required, maximum 300 characters
- `trackingNumber`: required, maximum 60 characters
- `deliveryNote`: optional, maximum 500 characters
- `courierId`: optional positive courier ID

The request does not contain status or lifecycle timestamps. MapStruct ignores
those fields; dispatch and confirmation times are assigned by the server.
`DeliveryDto` returns the status, tracking information, timestamps, courier and
order identifiers, and the associated order's shipping method and type.

## Delivery status workflow

The enum contains `PREPARING`, `SENT`, `DELIVERED`, `FAILED`, and `CANCELLED`.
The delivery actions enforce these transitions:

```text
PREPARING --send--> SENT --confirm--> DELIVERED
```

Sending is accepted only from `PREPARING` and sets `sendDate`. Confirmation is
accepted only from `SENT` and sets `receiveDate`. Invalid or repeated actions
raise `InvalidDeliveryStatusTransitionException`, which is returned as HTTP
`409 Conflict` by the shared exception mapper.

Order processing has additional server-side behavior: pickup orders are marked
delivered during preparation, and cancelling an order marks its delivery
`CANCELLED`. `FAILED` is defined in the enum, but this package currently has no
API action that sets it. No carrier dispatch or delivery confirmation is
performed outside the application's own status and timestamp updates.

Delivery service methods run in a transaction. When a delivery belongs to an
order, status operations lock the order and delivery before updating them. The
DTO mapper reads associated courier and order data inside that service
persistence context.

## HTTP API

All endpoints are relative to `/api/v1`. Successful JSON responses use the
shared `ApiResponse` envelope. No delivery-specific role annotations are
declared; effective access depends on the application's and TomEE's security
configuration.

### Couriers

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/couriers` | List active couriers |
| `GET` | `/api/v1/couriers/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/couriers/{id}` | Get one courier |
| `POST` | `/api/v1/couriers` | Create a courier; returns `201 Created` |
| `PUT` | `/api/v1/couriers/{id}` | Update a courier |
| `DELETE` | `/api/v1/couriers/{id}` | Soft-delete an unused courier; returns `204 No Content` |

Courier email duplication is checked by the service. Deletion is rejected when
any delivery row, including a soft-deleted one, still references the courier.
There is no database unique constraint on courier email, so the service check
alone does not prevent concurrent duplicate-email inserts.

### Deliveries

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/deliveries` | List deliveries; optional `?courierId={id}` filter |
| `GET` | `/api/v1/deliveries/page?page=0&size=10` | Return a page; optional `courierId` filter; size is limited to 1-100 |
| `GET` | `/api/v1/deliveries/{id}` | Get one delivery |
| `GET` | `/api/v1/deliveries/tracking/{number}` | Find an active delivery by tracking number |
| `POST` | `/api/v1/deliveries` | Create a delivery; returns `201 Created` |
| `PUT` | `/api/v1/deliveries/{id}` | Update an eligible delivery |
| `DELETE` | `/api/v1/deliveries/{id}` | Soft-delete an eligible delivery; returns `204 No Content` |
| `POST` | `/api/v1/deliveries/{id}/send` | Dispatch a `PREPARING` delivery |
| `POST` | `/api/v1/deliveries/{id}/confirm` | Confirm a `SENT` delivery |

Only standalone deliveries in `PREPARING` can be edited or deleted. A delivery
linked to an order must be managed through that order's workflow. Invalid
request fields return `400 Bad Request`; missing IDs return `404 Not Found`;
business-rule conflicts return `409 Conflict`.

## Tracking number uniqueness and database setup

The service checks for an existing active tracking number before saving. To
protect against concurrent requests, PostgreSQL also needs a partial unique
index that applies only to active rows:

```sql
CREATE UNIQUE INDEX ux_deliveries_tracking_number_active
    ON deliveries (tracking_number)
    WHERE deleted = false;
```

The manual migration at
`src/main/resources/db/manual/V20261207__active_delivery_tracking_number_unique.sql`
removes a single-column unique constraint on `tracking_number` and creates this
index. It is not run automatically by a migration framework. Before applying
it, ensure the table and `deleted` column exist and remove any duplicate active
tracking numbers. The application maps violations of this index to a duplicate
tracking-number business error.

The current `persistence.xml` uses `hibernate.hbm2ddl.auto=update`. Hibernate
does not manage this partial index as a versioned migration. Apply and verify
the manual migration against the target schema as part of a reviewed database
change, and back up existing data before deployment. The persistence setting
does not replace a migration and rollback plan.

## Verification status

No automated test sources are currently present under `src/test` for this
package. The UI and PostgreSQL migration have not been verified through a
browser or a live database in this documentation update. The API and behavior
described above reflect the source code and configuration currently in the
repository.
