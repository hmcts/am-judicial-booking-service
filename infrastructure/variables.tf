variable "product" {
  type = string
}

variable "raw_product" {
  type    = string
  default = "am"
}

variable "component" {
  type = string
}

variable "location" {
  type    = string
  default = "UK South"
}

variable "env" {
  type = string
}

variable "subscription" {
  type = string
}

variable "common_tags" {
  type = map(string)
}

variable "team_name" {
  type    = string
  default = "AM"
}

////////////////////////////////
// Database
////////////////////////////////

variable "postgresql_user" {
  type    = string
  default = "am"
}

variable "database_name" {
  type    = string
  default = "judicial_booking"
}

variable "database_sku_name" {
  # this var seems to be unused, please ignore
  type    = string
  default = "GP_Gen5_2"
}

variable "database_sku_capacity" {
  type    = string
  default = "2"
}

variable "database_storage_mb" {
  type    = string
  default = "51200"
}

variable "aks_subscription_id" {
}

variable "jenkins_AAD_objectId" {
  type        = string
  description = "(Required) The Azure AD object ID of a user, service principal or security group in the Azure Active Directory tenant for the vault. The object ID must be unique for the list of access policies."
}

variable "enable_schema_ownership" {
  type        = bool
  default     = false
  description = "Enables the schema ownership script. Change this to true if you want to use the script. Defaults to false"
}

variable "force_schema_ownership_trigger" {
  default     = ""
  type        = string
  description = "Update this to a new value to force the schema ownership script to run again."
}

variable "kv_subscription" {
  default     = "DCD-CNP-DEV"
  type        = string
  description = "Update this with the name of the subscription where the single server key vault is. Defaults to DCD-CNP-DEV."
}

# If this var isn't explicit in your repo, your team would be inheriting this value from the shared module (link below)
# https://github.com/hmcts/terraform-module-postgresql-flexible/blob/d8285a4b9165041300adbe12aa23bb0bd74eca7e/inputs-optional.tf#L22
variable "pgsql_sku" {
  description = "The PGSql flexible server instance sku"
  # this team's repo configures servers to all be "GP_Standard_D2s_v3" 
  default     = "GP_Standard_D2s_v3"
}

variable "pgsql_version" {
  description = "The Postgres Major version to provision"
  # this is set to match your current server's oldest version as a 'baseline'
  # per environment defaults are configured in the .tfvars files
  default     = "15"
  # It is not possible to roll back after a major version change
  # please check documentation for further info
}

variable "action_group_name" {
  description = "The name of the Action Group to create."
  type        = string
  default     = "action_group"
}

variable "email_address_key" {
  description = "Email address key in azure Key Vault."
  type        = string
  default     = "db-alert-monitoring-email-address"
}

variable "email_address_key_vault_id" {
  description = "Email address Key Vault Id."
  type        = string
  default     = ""
}