# Orders Package

This package manages customer orders, order items, order status changes, and
the coordination of associated deliveries. It validates customers and products,
captures product prices in order lines, calculates totals, and exposes REST
endpoints for the order lifecycle.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Validated order and item requests and response records; invoice payment request data |
| `entity` | JPA entities for orders and their product lines |
| `entity.enums` | Order type, order status, shipping method, and shipping status values |
| `exception` | Business errors for missing or inactive references, duplicate lines, and invalid order operations |
| `mapper` | MapStruct mappings between order entities, requests, and response DTOs |
| `repository` | JPA persistence and customer-order queries |
| `rest` | HTTP endpoints for order queries, updates, and status actions |
| `service` | Order use-case contract and implementations, including an inventory helper |

## Data model and requests

`Order` stores its customer, order type and status, shipping method and status,
discounted total, payment totals, optional inventory association, order items,
and optional delivery. `OrderItem` stores a product, quantity, and the unit
price captured when the order was prepared. Both entities inherit identity,
optimistic-locking, audit timestamps, and soft-delete support from
`BaseEntity`.

`OrderRequest` requires a nonempty list of order items, a positive customer ID,
a shipping method, and an order type. Each item requires a positive product ID
and quantity. Discount is optional, must be nonnegative, and is limited to 13
integer digits and two fractional digits. Delivery address is optional in the
request and limited to 300 characters; the delivery service requires it for
shipping methods other than pickup. Courier ID is optional in validation but
is required by the delivery service when the method is `COURIER`.

The service resolves an active customer and active products. It rejects
repeated product IDs in one order, validates product prices, and copies each
current product price into the order item. The subtotal is the sum of
`quantity * unitPrice`; a missing discount is treated as zero, and discount
cannot exceed the subtotal. The order total is subtotal minus discount.

`OrderDto` exposes order lines, customer details, totals, payment amounts,
order and shipping statuses, inventory and delivery details, and flags that
indicate whether the order is editable or cancellable. `InvoicePaymentRequest`
is shared with the financials package for registering cash, card, or cheque
payments against an order.

## Order and shipping lifecycle

Order status values are `NEW`, `CONFIRMED`, and `CANCELLED`. New orders begin in
`NEW` and can be edited, deleted, cancelled, or confirmed. Only `NEW` orders
can be edited or cancelled. Confirmation moves an order to `CONFIRMED`.

Shipping status values are `PENDING`, `SHIPPED`, `DELIVERED`, and `CANCELLED`.
For `POST` and `COURIER` methods, a delivery starts in preparation with pending
shipping. A courier shipment requires an active courier. A `PICKUP` order is
marked delivered during delivery preparation. Dispatch requires a confirmed
order with pending shipping; delivery confirmation requires shipped status.
Cancelling a new order also cancels its associated delivery and shipping state.

The delivery lifecycle itself is delegated to the `delivery` package. Order
dispatch calls its send operation, and order delivery confirmation calls its
delivery confirmation operation.

## HTTP API

The JAX-RS application is rooted at `/api/v1`. Successful JSON responses use
the shared `ApiResponse` response format. `OrderApi` declares no
order-specific security annotations; effective access depends on the
application and TomEE security configuration.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/orders` | List active orders |
| `GET` | `/api/v1/orders/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/orders/customer/{id}` | List orders belonging to a customer |
| `GET` | `/api/v1/orders/{id}` | Get one order |
| `POST` | `/api/v1/orders` | Create an order; returns `201 Created` |
| `PUT` | `/api/v1/orders/{id}` | Update an editable order |
| `DELETE` | `/api/v1/orders/{id}` | Delete an editable order; returns `204 No Content` |
| `PUT` | `/api/v1/orders/{id}/confirm` | Confirm a new order |
| `PUT` | `/api/v1/orders/{id}/cancel` | Cancel a new order |
| `PUT` | `/api/v1/orders/{id}/ship` | Dispatch a confirmed order with pending shipping |
| `PUT` | `/api/v1/orders/{id}/deliver` | Confirm delivery for a shipped order |
| `POST` | `/api/v1/orders/{id}/payments` | Register an order payment; returns `201 Created` with a Location header for the payment |

### Create an order

```http
POST /api/v1/orders
Content-Type: application/json

{
  "orderItems": [
    { "productId": 24, "quantity": 2 }
  ],
  "customerId": 42,
  "shippingMethod": "COURIER",
  "orderType": "SELL",
  "discount": 5.00,
  "deliveryAddress": "10 Main Street",
  "courierId": 7
}
```

## Inventory and payment integration

`OrderInventoryService` contains methods to lock inventories and apply or
reverse stock movements. `BUY` orders increase stock and `SELL` orders decrease
it; each movement is recorded as an inventory transaction. However, the
current `OrderServiceImpl` does not call this helper, and `OrderRequest` does
not include an inventory ID. Order creation, confirmation, cancellation, and
deletion through `OrderApi` therefore do not currently apply or reverse
inventory stock through this helper.

Invoice payment registration is handled by the `financials` package. That
package uses `InvoicePaymentRequest` through `POST /api/v1/orders/{id}/payments`.
Cash and card payments are posted immediately; cheque payments reserve the
order balance and remain pending until cleared or bounced. Payment listing and
subsequent lifecycle actions remain available through the `/api/v1/payments`
resources. Each POST represents a new payment; clients must avoid retrying an
uncertain submission because the current API has no idempotency key.

## Errors and persistence notes

Missing order IDs return `404 Not Found`. Invalid request fields and invalid
shipping input return `400 Bad Request`. Missing customers or products,
inactive products, duplicate order items, invalid status changes, and attempts
to edit a non-`NEW` order are business errors returned as `409 Conflict` by
the shared exception mapper.

Order queries exclude soft-deleted orders. Deleting an editable order uses its
soft-delete mapping. Order items are associated with the order using cascade
and orphan removal.
