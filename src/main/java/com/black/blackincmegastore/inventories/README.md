# Inventories Package

The `inventories` package manages storage locations, product stock entries, and the ledger of stock movements. It uses the product package to associate each stock entry with a product and the shared core package for persistence, pagination, mapping, logging, and base entity behavior.

## Package structure

- `dto`: API request and response records for inventories, stock entries, and transactions.
- `entity`: JPA entities for inventories, product stock entries, and transaction history.
- `entity.enums`: transaction direction and reference categories.
- `exception`: business exceptions for missing resources, duplicate entries, invalid quantities, and deletion constraints.
- `mapper`: MapStruct mappings between entities, requests, and DTOs.
- `repository`: persistence queries, including low-stock search and row locking for stock updates.
- `rest`: JSON REST resources.
- `service` and `service.impl`: service contracts and business rules.

## Data model and rules

An `Inventory` has a name and location. An `InventoryItem` links one product to one inventory and stores its quantity, minimum quantity, batch number, and optional expiration date. A database uniqueness constraint prevents more than one stock item for the same inventory and product pair.

A new stock item starts with quantity zero. Its inventory and product associations are selected at creation and cannot be changed later; create a separate stock entry for a different pair. The service can restore a previously deleted matching stock row when its quantity is zero. An item cannot be deleted while its quantity is nonzero or while it has transaction history. An inventory cannot be deleted while it has active stock entries. Entities use soft deletion, and normal repository queries exclude deleted rows.

`InventoryTransaction` is the stock ledger. `IN` and `RETURN` add a positive quantity, `OUT` subtracts a positive quantity, and `ADJUSTMENT` adds a signed, nonzero correction. The resulting stock balance must not become negative. Transaction registration locks the target item for update, changes its balance, and saves the corresponding ledger entry within the transaction. The transaction reference type identifies an `ORDER` or `MANUAL` source; `referenceId` is optional.

## REST endpoints

All resources produce and consume JSON. Resource classes default to the `admin` role; the read endpoints listed below explicitly allow unauthenticated access through `@PermitAll`.

### Inventories ? `/inventories`

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| `GET` | `/inventories` | Public | Lists inventories. |
| `GET` | `/inventories/page?page=0&size=10` | Public | Returns a page; page must be nonnegative and size must be 1?100. |
| `GET` | `/inventories/{id}` | Public | Gets one inventory. |
| `GET` | `/inventories/{id}/items` | Public | Gets stock entries in an existing inventory. |
| `POST` | `/inventories` | Admin | Creates an inventory; returns `201 Created`. |
| `PUT` | `/inventories/{id}` | Admin | Updates its name and location. |
| `DELETE` | `/inventories/{id}` | Admin | Deletes an empty inventory; returns `204 No Content`. |

`InventoryRequest` requires a nonblank name and location of at most 60 characters. Inventory names must be unique.

### Stock entries ? `/inventory-items`

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| `GET` | `/inventory-items` | Public | Lists stock entries. |
| `GET` | `/inventory-items/low-stock` | Public | Lists entries where quantity is below minimum quantity. |
| `GET` | `/inventory-items/page?page=0&size=10` | Public | Returns a page; page must be nonnegative and size must be 1?100. |
| `GET` | `/inventory-items/{id}` | Public | Gets one stock entry. |
| `POST` | `/inventory-items` | Admin | Creates a zero-quantity entry; returns `201 Created`. |
| `PUT` | `/inventory-items/{id}` | Admin | Updates minimum quantity, batch number, and expiration date. The inventory/product pair must remain unchanged. |
| `DELETE` | `/inventory-items/{id}` | Admin | Deletes an eligible entry; returns `204 No Content`. |

`InventoryItemRequest` requires inventory and product identifiers, a minimum quantity, and a nonblank batch number no longer than 60 characters. Expiration date is optional.

### Transactions ? `/inventory-items/{itemId}/transactions`

| Method | Path | Access | Behavior |
| --- | --- | --- | --- |
| `GET` | `/inventory-items/{itemId}/transactions` | Public | Lists the item's transaction history. |
| `POST` | `/inventory-items/{itemId}/transactions` | Admin | Applies a stock movement and records it; returns `201 Created`. |

`InventoryTransactionRequest` requires a quantity, transaction type, reference type, and nonblank reason of at most 150 characters. `referenceId` is optional. Quantities for `IN`, `OUT`, and `RETURN` must be positive; adjustment quantity must be nonzero. An `OUT` or negative adjustment that would produce a negative balance is rejected.

## Exceptions

The package defines business exceptions for duplicate inventory names, duplicate product entries, missing inventories/products, invalid quantities, insufficient stock, and attempts to delete nonempty inventories or stock entries. REST resources also return `404 Not Found` when a requested inventory or stock item is absent.
