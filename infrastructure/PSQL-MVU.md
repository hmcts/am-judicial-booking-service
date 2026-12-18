# PostgreSQL major version upgrade (MVU)

This change makes the PostgreSQL major version configurable per environment, and upgrades **aat** from 15 to 17 first.

It does **not** change the server SKU (hardware). That is covered separately in the SKU change.

## What changes

| File | Change |
|---|---|
| `variables.tf` | Adds `pgsql_version` (default `"15"`, the current version everywhere). |
| `main.tf` | Passes `var.pgsql_version` to the module instead of the hard-coded `"15"`. |
| `terraform.tf` | Raises the `azurerm` provider constraint from `~> 4.0` to `~> 4.46` (see [Provider behaviour](#provider-behaviour)). |
| `aat.tfvars` | Sets `pgsql_version = "17"`, and keeps `pgsql_sku` on the current `GP_Standard_D2s_v3`. |
| `prod.tfvars` | Explicitly pins prod to `"15"`. |

## Per-environment result

| Environment | Version | Effect |
|---|---|---|
| aat | 17 | In-place upgrade 15 -> 17 |
| preview | 15 (default) | No change |
| demo | 15 (default) | No change |
| prod | 15 (pinned) | No change |

Promote to other environments by setting `pgsql_version` in their `<env>.tfvars` once aat has been verified.

## Provider behaviour

How `azurerm_postgresql_flexible_server` handles a `version` change depends on the provider version:

| azurerm | Raise version (e.g. 15 -> 17) | Lower version |
|---|---|---|
| < 4.27.0 | Destroy and recreate (data lost), unless `create_mode = "Update"` | Destroy and recreate |
| >= 4.27.0 | In-place upgrade, regardless of `create_mode` | Destroy and recreate |

Version `17` is only accepted from azurerm 4.46.0. The repo has no provider lock file, so the constraint is raised to `~> 4.46` to guarantee the in-place behaviour. The module's default `create_mode = "Default"` is fine and does not need changing.

## What happens during the upgrade (Azure)

- Azure runs upgrade prechecks (for example unsupported extensions). If they fail, nothing changes and the server stays on 15.
- If the prechecks pass, Azure stops the server, takes an implicit backup, and upgrades it in place with `pg_upgrade`. Data, users, server name and connection strings are kept, so **no data is lost**.
- The server is **unavailable for the duration of the upgrade**. This depends on database size and number of objects.
- **There is no rollback.** The only way back to 15 is a point-in-time restore (to a time before the upgrade) onto a new server. Do **not** set `pgsql_version` back to `"15"` in Terraform: that destroys and recreates the server.
- The server name keeps its `v15` suffix (`am-judicial-booking-service-postgres-db-v15-aat`), as does the Terraform module name. This is cosmetic, and renaming either would recreate the server.

## Before applying

1. Run [upgrade validation checks](https://learn.microsoft.com/en-us/azure/postgresql/configure-maintain/how-to-run-upgrade-validation-checks) against the server and resolve any blocking issues (for example extensions).
2. Make sure the server has at least 10-20% free storage.
3. Check the Terraform plan shows the server as `~ update in-place` with only `version` changing. **Stop if it shows `-/+ must be replaced`.**
4. Agree a window for the downtime, and check the application against PostgreSQL 17 afterwards.

## References

- [Major version upgrades](https://learn.microsoft.com/en-us/azure/postgresql/configure-maintain/concepts-major-version-upgrade)
- [azurerm 4.27.0 changelog: downgrading `version` forces a new resource](https://github.com/hashicorp/terraform-provider-azurerm/blob/main/CHANGELOG-v4.md#4270-april-25-2025)
