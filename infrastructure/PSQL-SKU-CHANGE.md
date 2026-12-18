# PostgreSQL flexible server SKU change

This change makes the database server SKU (the compute hardware and size the server runs on) configurable per environment, and trials a move from `GP_Standard_D2s_v3` to `GP_Standard_D2ds_v5` in **preview** first.

It does **not** change the PostgreSQL major version. That is covered separately in the MVU (major version upgrade) change.

## What changes

| File | Change |
|---|---|
| `variables.tf` | Documents `pgsql_sku` (default `GP_Standard_D2s_v3`, unchanged) and adds `type = string`. Marks the unused legacy `database_sku_name` variable. |
| `preview.tfvars` | Sets `pgsql_sku = "GP_Standard_D2ds_v5"`. |
| `prod.tfvars` | Explicitly pins prod to its current `GP_Standard_D2s_v3`. |

`main.tf` already passes `var.pgsql_sku` to the `hmcts/terraform-module-postgresql-flexible` module, so no change is needed there.

## Per-environment result

| Environment | SKU | Effect |
|---|---|---|
| preview | `GP_Standard_D2ds_v5` | Server moves to new hardware |
| aat | `GP_Standard_D2s_v3` (default) | No change |
| demo | `GP_Standard_D2s_v3` (default) | No change |
| prod | `GP_Standard_D2s_v3` (pinned) | No change |

Promote the new SKU to other environments by setting `pgsql_sku` in their `<env>.tfvars` once preview has been verified.

## What happens when the SKU changes

- Terraform updates `sku_name` on the existing `azurerm_postgresql_flexible_server` **in place**. The server is not recreated.
- Azure moves the server onto the new compute and restarts it. Storage is separate from compute, so **no data is lost**.
- Expect a short outage. With Azure's near-zero downtime scaling this is usually 10-30 seconds (plus ~30s DNS TTL). If that can't be used (for example subnet IP or quota limits), regular scaling takes roughly 2-10 minutes. New connections fail and uncommitted transactions are rolled back during the switch.
- Rolling back is the same operation in reverse: set the previous SKU and apply (another restart).

`GP_Standard_D2s_v3` and `GP_Standard_D2ds_v5` are both General Purpose, 2 vCores, 8 GiB memory. The v5 is a newer hardware generation.

## Before applying

1. Check the Terraform plan shows the server as `~ update in-place` with only `sku_name` changing. Stop if it shows `-/+ must be replaced`.
2. Apply outside busy periods, as the restart drops active connections.

## References

- [Compute options](https://learn.microsoft.com/en-us/azure/postgresql/compute-storage/concepts-compute)
- [Scaling resources](https://learn.microsoft.com/en-us/azure/postgresql/flexible-server/concepts-scaling-resources)
