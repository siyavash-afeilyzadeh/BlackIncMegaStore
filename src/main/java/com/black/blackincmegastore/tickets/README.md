# Tickets Package

This package manages support tickets and the messages attached to them. It
provides ticket listing, creation, updates, soft deletion, closure, and message
handling through JAX-RS endpoints backed by JPA repositories and transactional
services.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | Validated ticket and message requests and response records |
| `entity` | JPA entities for tickets and ticket messages |
| `entity.enums` | Ticket lifecycle statuses |
| `exception` | Business errors for closed tickets and missing users or senders |
| `mapper` | MapStruct mappings between entities, requests, and response DTOs |
| `repository` | JPA queries for tickets and their messages |
| `rest` | HTTP resources for tickets and ticket messages |
| `service` | Ticket and message use-case contracts and implementations |

## Data model and requests

`Ticket` stores a subject, its owning user, and a `TicketStatus`. A ticket has
many messages. `TicketMessage` stores its ticket, sender, and text content.
Both entities inherit identity, optimistic-locking, audit timestamps, and
soft-delete support from `BaseEntity`.

`TicketRequest` requires a nonblank subject of at most 150 characters and a
user ID. The service uses the user ID when creating a ticket; during update,
the service changes only the subject and keeps the existing owner and status.
New tickets always start in `OPEN` status.

`TicketMessageRequest` requires a sender ID and nonblank message content of at
most 2,000 characters. The service verifies that the sender is an active user
and assigns the ticket and sender relationships itself.

`TicketDto` exposes ticket identifiers, creation and update timestamps,
subject, owner username and ID, and status. `TicketMessageDto` exposes message
creation time, ticket ID, sender ID and username, and message text.

## Ticket status workflow

The supported statuses are `OPEN`, `IN_PROGRESS`, and `CLOSED`.

```text
OPEN --message from someone other than the ticket owner--> IN_PROGRESS
OPEN or IN_PROGRESS --close--> CLOSED
```

The owner can add a message without changing the current status. A message
sent by another user moves the ticket to `IN_PROGRESS`. Messages cannot be
added after closure, and closed tickets cannot be updated or closed again.
There is no endpoint to reopen a ticket or manually set `IN_PROGRESS`.

## HTTP API

The JAX-RS application is rooted at `/api/v1`. Successful JSON responses use
the shared `ApiResponse` response format. Ticket listing, paginated listing,
ticket lookup, and message listing are explicitly marked `@PermitAll`. The
other operations declare no ticket-specific role annotation, so their
effective access depends on the application's and TomEE's security
configuration.

### Tickets

| Method | Path | Purpose | Access annotation |
| --- | --- | --- | --- |
| `GET` | `/api/v1/tickets` | List active tickets; optional `?userId={id}` filter | `@PermitAll` |
| `GET` | `/api/v1/tickets/page?page=0&size=10` | Return a page; size is limited to 1-100 | `@PermitAll` |
| `GET` | `/api/v1/tickets/{id}` | Get one ticket | `@PermitAll` |
| `POST` | `/api/v1/tickets` | Create a ticket; returns `201 Created` | None declared |
| `PUT` | `/api/v1/tickets/{id}` | Update an open ticket's subject | None declared |
| `DELETE` | `/api/v1/tickets/{id}` | Soft-delete a ticket; returns `204 No Content` | None declared |
| `POST` | `/api/v1/tickets/{id}/close` | Close an open ticket | None declared |

### Ticket messages

| Method | Path | Purpose | Access annotation |
| --- | --- | --- | --- |
| `GET` | `/api/v1/tickets/{ticketId}/messages` | List messages for a ticket | `@PermitAll` |
| `POST` | `/api/v1/tickets/{ticketId}/messages` | Add a message; returns `201 Created` | None declared |

### Create a ticket

```http
POST /api/v1/tickets
Content-Type: application/json

{
  "subject": "Unable to access my account",
  "userId": 42
}
```

### Add a message

```http
POST /api/v1/tickets/123/messages
Content-Type: application/json

{
  "senderId": 42,
  "content": "I still need help signing in."
}
```

## Errors and persistence notes

Missing ticket IDs are returned as `404 Not Found`. Validation errors return
`400 Bad Request`. `TicketClosedException` and `UserNotFoundException` extend
`BusinessException`; the shared exception mapper therefore returns them as
`409 Conflict`, including a missing user or message sender.

Ticket and message queries use the shared repository behavior, which excludes
soft-deleted entities. Deleting a ticket uses its Hibernate soft-delete
mapping. This package has no separate message deletion or ticket-reopen
operation.
