# Products Package

This package manages catalog products and their categories. Products are
assigned to categories, and categories may form a parent-child hierarchy. The
package exposes REST endpoints backed by JPA repositories and transactional
services.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Validated product and category requests and response records |
| `entity` | JPA entities for products and product categories |
| `exception` | Business errors for duplicate names, missing categories, and invalid category operations |
| `mapper` | MapStruct mappings between entities, requests, and response DTOs |
| `repository` | JPA queries for products and category relationships |
| `rest` | HTTP endpoints for product and category operations |
| `service` | Product and category use-case contracts and implementations |

## Data model and requests

`Product` stores a name, price, optional description, active flag, and required
category. `ProductCategory` stores a title, optional description, active flag,
and optional parent category. Both entities inherit identity,
optimistic-locking, audit timestamps, and soft-delete support from `BaseEntity`.

`ProductRequest` requires a nonblank name of at most 30 characters, a positive
price, and a positive category ID. Description is optional and limited to 200
characters. The optional `active` value maps to the product entity's
`isActive` property.

`ProductCategoryRequest` requires a nonblank title of at most 30 characters.
Description is optional and limited to 200 characters. The optional
`isActive` value controls the category's active flag, and `parentId` may name a
positive parent category ID or be omitted to create a root category.

`ProductDto` returns product details, active status, and category ID and title.
`ProductCategoryDto` returns category details, active status, and the parent
category ID when one exists.

## Category hierarchy and business rules

Category titles and product names are checked for duplicates by their
respective services. The checks use active records; the entities do not
declare database unique constraints for these values, so simultaneous requests
may still create duplicates.

When setting a parent category, the service rejects a category as its own
parent and checks the ancestor chain to prevent a circular hierarchy. A
category cannot be deleted while products or child categories reference it.
Products can be soft-deleted through their own endpoint.

## HTTP API

The JAX-RS application is rooted at `/api/v1`. Successful JSON responses use
the shared `ApiResponse` response format. These resources do not declare
product-specific security annotations; effective access depends on the
application and TomEE security configuration.

### Products

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/products` | List products; optional `?categoryId={id}` filter |
| `GET` | `/api/v1/products/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/products/{id}` | Get one product |
| `POST` | `/api/v1/products` | Create a product; returns `201 Created` |
| `PUT` | `/api/v1/products/{id}` | Update a product |
| `DELETE` | `/api/v1/products/{id}` | Soft-delete a product; returns `204 No Content` |

### Product categories

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/products/categories` | List categories |
| `GET` | `/api/v1/products/categories/page?page=0&size=10` | Return a page; size is limited to 1-100 |
| `GET` | `/api/v1/products/categories/{id}` | Get one category |
| `POST` | `/api/v1/products/categories` | Create a category; returns `201 Created` |
| `PUT` | `/api/v1/products/categories/{id}` | Update a category and its parent assignment |
| `DELETE` | `/api/v1/products/categories/{id}` | Delete an unused category; returns `204 No Content` |
| `GET` | `/api/v1/products/categories/{id}/sub-categories` | List direct child categories |

### Create a product

```http
POST /api/v1/products
Content-Type: application/json

{
  "name": "Wireless keyboard",
  "price": 49.90,
  "description": "Compact keyboard",
  "active": true,
  "categoryId": 12
}
```

### Create a category

```http
POST /api/v1/products/categories
Content-Type: application/json

{
  "title": "Keyboards",
  "description": "Computer keyboards",
  "isActive": true,
  "parentId": 5
}
```

Omit `parentId` or pass `null` to create a root category.

## Errors and persistence notes

Missing product or category IDs return `404 Not Found`. Invalid request fields
return `400 Bad Request`. Duplicate names or titles, invalid parent
relationships, missing category references, and attempts to delete a category
that is still in use raise business exceptions and are returned as
`409 Conflict` by the shared exception mapper.

Repository queries exclude soft-deleted records. Deleting a product or
category marks it deleted through the configured Hibernate soft-delete
mapping; category deletion is additionally guarded against existing products
and child categories.
