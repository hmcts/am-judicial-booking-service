enable_schema_ownership = true
kv_subscription         = "DCD-CNP-DEV"

# this would request an upgrade to psql v17 on next terraform run
pgsql_version           = "17" 
# this would cause terraform to reallocate the server onto new hardware
pgsql_sku               = "GP_Standard_D2ds_v5"
# hardware info
# https://learn.microsoft.com/en-us/azure/postgresql/compute-storage/concepts-compute
# The name of the SKU, follows the tier + name pattern (e.g. B_Standard_B1ms, 
# B_Standard_B2ats_v2, GP_Standard_D2s_v3, GP_Standard_D4s_v6, MO_Standard_E4s_v3).