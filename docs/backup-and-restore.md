# Backup and Restore

PostgreSQL records and uploaded attachment files occupy separate persistent volumes. A complete application backup must capture both and record the image/configuration versions used to create it.

## PostgreSQL backup

Run these shell examples from WSL or another Bash environment with the Compose
project directory mounted. With the Compose services running and `.env`
configured:

```bash
mkdir -p backups
docker compose exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --format=custom' > backups/blackinc-postgres.dump
```

The dump is written to the host; keep the backup directory protected because it contains application data. Verify the command exit status and retain an independent copy before upgrades.

## Attachment backup

```bash
docker compose exec -T app sh -c 'tar -C "$STORE_UPLOAD_DIR" -czf - .' > backups/blackinc-uploads.tar.gz
```

This archives the mounted upload directory. Keep the database and upload backups from the same maintenance window so attachment metadata and files remain aligned.

## Restore procedure

1. Identify and preserve the current database and upload volumes. Do not use `docker compose down --volumes` as a backup or restore step.
2. Stop the app while restoring to prevent writes.
3. Restore the PostgreSQL archive into an **empty, separately provisioned target database** using `pg_restore`. Do not restore over a live database without a reviewed replacement plan and verified backup.
4. Restore the upload archive into the corresponding uploads volume. Keep the app stopped and use the Compose app image as a one-off helper so it receives the same volume mount:
5. Confirm database and file backup integrity, ownership, permissions, and application configuration before starting the app.

Example restore command for an already-created empty target database:

```bash
docker compose exec -T postgres sh -c 'pg_restore --no-owner -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < backups/blackinc-postgres.dump
```

The example targets the Compose-configured database and is suitable only when that database is empty and intentionally selected for restore. It does not drop objects. Do not run it against the existing application database as a casual recovery step.

For an empty or intentionally selected upload volume, restore the archive with:

```bash
docker compose run --rm --no-deps -T --entrypoint sh app -c 'tar -C "$STORE_UPLOAD_DIR" -xzf -' < backups/blackinc-uploads.tar.gz
```

This extracts files into the Compose `uploads-data` volume and may overwrite same-named files. Test the full procedure using a separate Compose project/volume before relying on it for recovery. Restore commands are operationally sensitive; none were executed while preparing this documentation.

## Retention and upgrades

- Store backups outside the Docker host and restrict access.
- Keep encrypted copies where the environment requires encryption at rest.
- Periodically verify restores on an isolated environment.
- Before changing PostgreSQL major versions, follow PostgreSQL's supported major-upgrade process; do not attach an existing data volume to a different major image and assume compatibility.
- Record the Compose project name because Compose prefixes logical volume names with that project name.
