# Attachments Package

This package manages attachment metadata through JPA and stores uploaded file
bytes on the server's local filesystem. The database record and the file are
handled separately: creating an attachment creates metadata first, and a
subsequent upload stores its content.

## Package structure

| Package | Responsibility |
| --- | --- |
| `dto` | API request, response, and download-content records |
| `entity` | JPA attachment entity and owner-type enum |
| `exception` | Attachment-specific business exceptions |
| `mapper` | MapStruct entity and DTO mappings |
| `repository` | JPA queries for attachment records |
| `rest` | HTTP endpoints for listing, metadata changes, upload, and download |
| `service` | Attachment use cases and their implementation |
| `storage` | Local filesystem storage for file bytes |

## Data model

An `Attachment` stores:

- An owner type and owner identifier. Supported owner types are `PRODUCT`,
  `USER`, `ORGANIZATION`, `BRANCH`, `TICKET`, `TICKET_MESSAGE`, `PAYMENT`, and
  `ORDER`.
- A display title, original file name, optional description, and optional
  keywords.
- The uploaded content's MIME type, byte size, and generated internal storage
  name.
- The shared `BaseEntity` identity, version, timestamps, and soft-delete state.

The owner is represented by its type and ID; this package does not declare a
direct JPA relationship to each possible owner entity. File names are checked
for duplicates within the same owner before a metadata record is created or
updated.

`AttachmentRequest` is used to create or update metadata. Bean Validation
requires an owner type, a positive owner ID, a nonblank title of at most 100
characters, and a nonblank file name of at most 255 characters. Description and
keywords are optional and limited to 500 characters each.

`AttachmentDto` exposes metadata without exposing the internal storage name.
`AttachmentContent` carries download metadata and an `InputStream` for the file
bytes.

## HTTP API

The JAX-RS application is rooted at `/api/v1`; attachment endpoints use the
`/attachments` resource path.

| Method | Path | Purpose | Access |
| --- | --- | --- | --- |
| `GET` | `/api/v1/attachments` | List all attachments, or filter by `ownerType` and `ownerId` when both are supplied | Public (`@PermitAll`) |
| `GET` | `/api/v1/attachments/page?page=0&size=10` | Return a page of attachments; size is limited to 1-100 | Public (`@PermitAll`) |
| `GET` | `/api/v1/attachments/{id}` | Get metadata for one attachment | Public (`@PermitAll`) |
| `POST` | `/api/v1/attachments` | Create an attachment metadata record | `admin` |
| `PUT` | `/api/v1/attachments/{id}` | Update attachment metadata | `admin` |
| `DELETE` | `/api/v1/attachments/{id}` | Soft-delete an attachment record | `admin` |
| `PUT` | `/api/v1/attachments/{id}/content` | Upload or replace file content | `attachment:file` |
| `GET` | `/api/v1/attachments/{id}/content` | Download stored file content | `attachment:file` |

Successful JSON responses are subject to the application's standard
`ApiResponse` response filter. File downloads use the attachment's stored MIME
type and return a `Content-Disposition: attachment` header.

### Create metadata

```http
POST /api/v1/attachments
Content-Type: application/json

{
  "ownerType": "PRODUCT",
  "ownerId": 42,
  "title": "Product manual",
  "fileName": "manual.pdf",
  "description": "User guide",
  "keywords": "manual,guide"
}
```

The response contains the new attachment DTO, including its generated `id`.
Use that ID for the content upload. If the owner already has an attachment with
the same original file name, the service raises a business exception and the
global exception mapper returns HTTP `409 Conflict`.

### Upload content

Send the raw file bytes as the request body. The request `Content-Type` becomes
the attachment's stored MIME type; if it is missing, the API uses
`application/octet-stream`.

```bash
curl -X PUT \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/pdf" \
  --data-binary @manual.pdf \
  http://localhost:8080/api/v1/attachments/123/content
```

### Download content

```bash
curl -L \
  -H "Authorization: Bearer <token>" \
  -o manual.pdf \
  http://localhost:8080/api/v1/attachments/123/content
```

An attachment with no uploaded content returns HTTP `404` from the download
endpoint. Missing attachment IDs also return `404`.

## File storage configuration

`FileStorage` resolves its directory in this order:

1. The JVM system property `STORE_UPLOAD_DIR`; if it is absent, the environment
   variable with the same name is used.
2. The default `${user.home}/mft-store/uploads` directory, when the selected
   value is absent or blank.

For example, set the JVM property when starting TomEE:

```text
-DSTORE_UPLOAD_DIR=/var/lib/blackinc/uploads
```

On Windows, use an appropriate absolute path, such as
`-DSTORE_UPLOAD_DIR=D:\BlackInc\uploads`.

The storage service creates the directory on the first upload. Each file is
written under a random UUID-based internal name; the original file name is kept
as metadata and is used in the download response. Keep this directory persistent
and include it in the application's backup and restore plan. It is not inside
the WAR or the database.

## Lifecycle and operational notes

1. Create an attachment record with `POST /attachments`.
2. Upload its bytes with `PUT /attachments/{id}/content`.
3. Read metadata or download the content using the returned attachment ID.
4. Delete the record with `DELETE /attachments/{id}`; the entity uses a soft
   delete mapping.

The current service does not delete old physical files when content is replaced
or when an attachment record is soft-deleted. Those files can remain in the
storage directory, so production deployments should define a cleanup or
retention process. This package also does not enforce a maximum upload size;
configure suitable request limits in the servlet container or reverse proxy.

Database persistence requires the JTA datasource referenced by the project's
`persistence.xml` to be available in TomEE. The attachment record is stored in
the database, while the actual file bytes remain on the configured filesystem.
