# Test the new hardware SKU in preview first (PostgreSQL version is unchanged).
# This resizes the existing server onto the new hardware in place - see PSQL-SKU-CHANGE.md.
# SKU names follow the tier + name pattern (e.g. B_Standard_B1ms, GP_Standard_D2s_v3, GP_Standard_D2ds_v5, MO_Standard_E4s_v3).
# https://learn.microsoft.com/en-us/azure/postgresql/compute-storage/concepts-compute
pgsql_sku = "GP_Standard_D2ds_v5"
