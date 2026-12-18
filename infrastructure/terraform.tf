provider "azurerm" {
  features {
    resource_group {
      prevent_deletion_if_contains_resources = false
    }
  }
}

provider "azurerm" {
  features {}
  skip_provider_registration = true
  alias                      = "postgres_network"
  subscription_id            = var.aks_subscription_id
}

terraform {
  backend "azurerm" {}

  required_providers {
    azurerm = {
      source = "hashicorp/azurerm"
      # >= 4.46 is required for PostgreSQL 17 and upgrades pgsql_version in place (see PSQL-MVU.md)
      version = "~> 4.46"
    }

    azuread = {
      source  = "hashicorp/azuread"
      version = "3.5.0"
    }
  }
}
