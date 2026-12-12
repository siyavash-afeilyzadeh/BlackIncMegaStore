# Contributing

Thank you for considering a contribution to BlackIncMegaStore.

## Before you begin

- Read the root [README](README.md) and relevant package documentation.
- For security-sensitive reports, follow [SECURITY.md](SECURITY.md) instead of opening a public issue with exploit details.
- Check existing issues and pull requests for related work.
- Avoid including credentials, personal data, database dumps, uploaded files, or local `.env` files in commits.

## Development setup

The project targets Java 25, Jakarta EE 10, and Maven WAR packaging. Local application deployment uses Apache TomEE 10.3.0 WebProfile and PostgreSQL; Redis provides the optional organization/department cache.

Copy `.env.example` to `.env` and set local-only configuration. Keep `.env` untracked. Build the WAR with:

```powershell
.\mvnw.cmd -DskipTests package
```

Run relevant automated checks for the change before submitting. Do not use a database containing irreplaceable data for development or restore verification.

## Change guidelines

- Keep changes focused and consistent with the package-by-feature structure.
- Preserve API request/response behavior unless the change intentionally updates the contract and its documentation.
- Put business rules in services, not JSP or browser JavaScript.
- Keep REST resources thin and use DTOs rather than exposing persistence entities.
- Maintain English source comments and documentation; keep frontend translations in both English and Persian dictionaries.
- Add or update package documentation when behavior changes.
- Do not include generated build output, IDE settings, secrets, or unrelated formatting changes.

## Pull requests

1. Explain the user-visible or architectural motivation.
2. Summarize implementation choices and relevant API/database effects.
3. List commands and checks actually run, including any that were skipped.
4. Include screenshots for UI changes when available, with no real user data.
5. Call out required configuration or migration steps without including secret values.

The project owner will review scope, correctness, security, documentation, and compatibility before merging.
