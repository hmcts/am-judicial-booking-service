enable_schema_ownership = true
kv_subscription         = "DCD-CNP-DEV"

# Major version upgrade (MVU) of the AAT server from 15 to 17 on the next terraform apply - see PSQL-MVU.md.
# This cannot be rolled back by setting it back to 15 (that would destroy and recreate the server).
pgsql_version = "17"
# Keep the SKU on the current hardware so only the version changes.
pgsql_sku = "GP_Standard_D2s_v3"
