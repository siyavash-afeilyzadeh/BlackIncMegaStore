# Frontend Foundation

## Current structure

```text
src/main/webapp/
  index.jsp
  people.jsp
  organization.jsp
  catalog.jsp
  operations.jsp
  finance.jsp
  tickets.jsp
  attachments.jsp
  courier-delivery.jsp
  assets/
    fonts/ (Inter and Vazirmatn WOFF2 files and license notices)
    css/ (design-system, i18n, courier, module-pages, people, organization)
    js/ (shared API and i18n utilities, page modules, English/Persian dictionaries)
  WEB-INF/fragments/
    app-head.jspf
    app-header.jspf
    app-sidebar.jspf
    i18n-head.jspf
    language-selector.jspf
```

All pages use the existing JSP and vanilla JavaScript stack and share the WAR
context path and centralized language dictionaries.

## Design system and typography

`assets/css/design-system.css` defines the shared light visual system: cool neutral
page surfaces, white panels, charcoal text, indigo actions, restrained state
colors, consistent spacing and radii, responsive tables, form controls, dialogs,
alerts, status badges, and the application shell. Keep page-specific CSS scoped
to its page and build on the shared `--color-*`, `--font-size-*`, `--space-*`,
`--radius-*`, and focus tokens.

The application self-hosts the Inter variable font for English and the Vazirmatn
variable font for Persian under `assets/fonts/`. Both are distributed under the
SIL Open Font License 1.1; the corresponding license notices are kept beside the
font files. The CSS font-face rules support weights 100 through 900 and use
`font-display: swap`. English is selected by default and Persian uses Vazirmatn
with Inter as a Latin fallback. No remote font requests are made.

The shared shell uses inline SVG navigation symbols in
`WEB-INF/fragments/app-sidebar.jspf`; labels remain separate translated spans so
language changes do not remove the icons. Layout and components use logical CSS
properties and inherit the selected document direction.

## JSP layout and navigation

`WEB-INF/fragments/app-head.jspf`, `app-header.jspf`, and `app-sidebar.jspf` are
shared includes. Include the shared head inside `<head>`, then use `.app-shell`,
`.app-header`, `.app-layout`, `.app-sidebar`, and `.app-main` for the responsive
application layout. Dashboard, People, Organization, Catalog, Operations,
Finance, Tickets, Attachments, and Courier & Deliveries use this shell. The
sidebar links to implemented page sections; standalone Employee Management
remains unavailable because the backend has no employee directory resource.

## Dashboard

The dashboard displays global record totals from the `totalElements` field of
one-record `PageResult` requests. Each endpoint uses the entity's
`@SQLRestriction("deleted = false")`, and its count query applies the same
entity restriction. The dashboard does not send additional filters. The page
requests run once in parallel on load and again only when the user selects
Refresh totals:

| Dashboard card | Endpoint | Verified result scope |
| --- | --- | --- |
| Orders | `/api/v1/orders/page?page=0&size=1` | All non-deleted orders; no order-status filter |
| Products | `/api/v1/products/page?page=0&size=1` | All non-deleted products, including inactive products |
| Deliveries | `/api/v1/deliveries/page?page=0&size=1` | All non-deleted deliveries; optional courier filter is not supplied and no delivery-status filter is applied |
| Inventory records | `/api/v1/inventories/page?page=0&size=1` | All non-deleted inventory records; each represents a named physical or logical storage location, not stock quantity |
| Support tickets | `/api/v1/tickets/page?page=0&size=1` | All non-deleted tickets; no user or ticket-status filter |

Each card has loading, unavailable, and loaded states. A failed metric shows a
safe, metric-specific message and does not substitute a value. Technical error
details are logged to the browser console only on localhost development hosts.
Recent order or delivery lists are omitted: the shared page query sorts by
ascending identifier, and `OrderDto` does not expose a creation timestamp.
Inventory stock totals, low-stock aggregates, open-ticket counts, and
outstanding-payment totals are also omitted because the existing API does not
provide a suitable bounded aggregate response.

## Bilingual interface

English is the default (`lang="en"`, `dir="ltr"`). Persian uses
`lang="fa"`, `dir="rtl"`. The early bootstrap in `i18n-head.jspf` reads and
validates `blackinc-language` from `localStorage` before styles render, then
sets the document language and direction. The shared language selector updates
the current page immediately and stores the selection for later pages and
sessions. If storage is unavailable or contains an unsupported value, English
is used.

`assets/js/i18n.js` exposes `StoreI18n`. It merges registered dictionaries,
translates elements marked with `data-i18n`, and updates supported text and
accessibility attributes through `textContent`/attribute assignment. For
dynamic UI use `StoreI18n.t(key, parameters)` and assign the result with
`textContent`; for dynamic elements, set `data-i18n` and optional JSON
`data-i18n-params` so later language changes update them. Missing keys retain
the original element text and produce a once-per-key console warning on local
development hosts. Add matching keys to both
`assets/js/translations/en.js` and `assets/js/translations/fa.js` using
`StoreI18n.register('en', {...})` and `StoreI18n.register('fa', {...})`.

Use `StoreI18n.locale` with `Intl.NumberFormat` and `Intl.DateTimeFormat` for
presentation-only formatting. Do not change API values, enum values, or
submitted numbers. Backend-provided names and arbitrary messages remain as
returned; only verified delivery status enum values have display translations.
Unrecognized values are shown unchanged. Generic localized failure text is
used for courier API failures so implementation details are not shown. Browser
native validation prompts may still use the browser's own locale.

For new CSS, inherit `html` direction and prefer logical properties such as
`margin-inline-start`, `padding-inline-end`, and `inset-inline-start`. Do not
set a fixed direction on components. Persian uses the locally bundled Vazirmatn variable font with Inter and system fallbacks; no remote fonts are loaded.

To add a JSP page, include `app-head.jspf` in `<head>` and use the shared header
fragment so the bootstrap, language selector, and translations remain common.
Mark static labels and accessible names with translation keys; call
`StoreI18n.apply(newSubtree)` after adding a translated subtree, or use
`StoreI18n.t` for safe dynamic rendering.

## JavaScript and API conventions

The shared head fragment sets `meta[name="api-base-path"]` to
`{contextPath}/api/v1`, so requests stay under the WAR's actual context path.
When a page loads `api.js` without the fragment, the script derives the context
path from its own `/assets/js/api.js` URL and appends `/api/v1`. If the script is
served from a different location, provide the meta tag explicitly.

`StoreApi.request(path, options)` preserves the method and supplied headers,
adds JSON content type for ordinary request bodies, and leaves multipart
`FormData` content type to the browser. It returns `null` for `204 No Content`,
unwraps `data` from a successful `{ success, status, message, data, errors,
timestamp }` envelope, and throws for either a non-success HTTP status or
`success: false`. Error messages use the envelope's `message` and its
`errors: string[]` details; plain-text error bodies are also surfaced. For
paged endpoints use `StoreApi.pageQuery(page, size, filters)`. REST resources
accept `page` and `size` (defaulting to `0` and `10`, generally limiting size to
100), and `PageResult` has zero-based `page`, `content`, `size`, `totalElements`,
and `totalPages`. `StoreApi.setLoading` provides a submit-control loading
helper. Continue to use the actual REST resources and DTOs; do not add mock data
or business rules in the browser.

The courier page continues to derive its API base from the JSP context path and
uses the same envelope and pagination fields. Its inline API integration keeps
the existing routes and payloads; dynamic labels, delivery status display, and
date formatting respond to the selected locale.

## People Management

`people.jsp` uses the shared header, sidebar, API utility, and bilingual
translation system. `assets/css/people.css` contains only page-specific layout
rules. The page lists users with zero-based server pagination (10 rows per
page), displays user details, creates and updates users, soft-deletes users,
loads and upserts each user's profile, and lists/creates/updates/deletes roles.
Role names and enabled status are presentation values; requests use the actual
role IDs and boolean status expected by the API.

The page uses these existing endpoints:

| Operation | Endpoint |
| --- | --- |
| User page | `GET /api/v1/users/page?page={page}&size=10` |
| User details | `GET /api/v1/users/{id}` |
| Create user | `POST /api/v1/users` |
| Update user | `PUT /api/v1/users/{id}` |
| Soft-delete user | `DELETE /api/v1/users/{id}` |
| Read profile | `GET /api/v1/users/{id}/profile` |
| Create or update profile | `PUT /api/v1/users/{id}/profile` |
| List roles | `GET /api/v1/roles` |
| Create, update, or delete role | `POST /api/v1/roles`, `PUT /api/v1/roles/{id}`, `DELETE /api/v1/roles/{id}` |

There is no user search/filter endpoint, profile collection endpoint, role
pagination, password reset endpoint, or permission-management endpoint, so the
page does not offer those features. User updates require a new password and
replace the submitted role assignments; the form explains this and sends role
IDs from the role list. When a user's returned role name cannot be matched to
an available role ID, editing is blocked to avoid accidentally clearing that
assignment. A profile lookup returning HTTP 404 is treated as not yet created;
other lookup failures leave profile editing disabled. Role deletion may fail
when the role remains assigned to a user.

All People Management strings are in the shared `people.*` dictionary namespace
in `assets/js/translations/en.js` and `assets/js/translations/fa.js`. New UI
strings must be added to both dictionaries; dynamic labels should use
`StoreI18n.t` and safe DOM text assignment. The shared API helper attaches the
HTTP status to request errors so the page can distinguish a missing profile
from other failures; user-facing errors remain localized and do not display
server details. User and role REST resources carry `@RolesAllowed("admin")`;
the page does not implement login or authorization and relies on the deployed
server's security configuration.

## Future page guidelines

- Add static and dynamic interface text to both dictionaries and keep the
  document's selected language and direction authoritative.
- Keep the JSP WAR deployment model and existing `/api/v1` contract.
- Reuse tokens and shared components before adding module-specific styles.
- Keep JSP fragments generic and reuse the common shell on each page.
- Build forms from actual request DTO fields and display server validation
  errors without exposing implementation details.
- Use semantic HTML, labels, keyboard focus states, responsive table wrappers,
  and explicit loading, empty, success, and error states.
- Only add navigation links for implemented pages.
