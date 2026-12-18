enable_schema_ownership = true
kv_subscription         = "DCD-CNP-DEV"

# Major version upgrade (MVU) of the AAT server from 15 to 17 on the next terraform apply
# This cannot be rolled back by setting it back to 15 (deploy a backup).
pgsql_version = "17"
# Keep the SKU on the current hardware so only the PSQL version changes.
pgsql_sku = "GP_Standard_D2s_v3"
