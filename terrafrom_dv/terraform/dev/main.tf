module "master_database" {
  source = "../modules/master-database"

  database_name = var.master_database_name
  owner_role    = var.database_owner_role
}

module "platform_multitenant_database" {
  count  = local.provision_platform_multitenant_db ? 1 : 0
  source = "../modules/shared-databases"

  database_name = var.multitenant_database_name
  owner_role    = var.database_owner_role
}

module "tenant_databases" {
  for_each = local.dedicated_tenants
  source   = "../modules/tenant-databases"

  tenant_key = each.key
  code       = each.value.code
  domain     = each.value.domain
  modules    = each.value.modules
  owner_role = var.database_owner_role
}

module "tenant_storage" {
  for_each = local.dedicated_tenants
  source   = "../modules/tenant-storage"

  tenant_key = each.key
}

module "shared_storage" {
  count  = local.provision_platform_multitenant_db ? 1 : 0
  source = "../modules/shared-storage"

  bucket_name = var.shared_storage_bucket_name
}

module "app_database_roles" {
  source = "../modules/app-database-roles"

  create_app_role = var.create_app_database_role
  role_name       = var.app_database_role_name
  role_password   = var.app_database_role_password
  database_names  = local.all_app_database_names
}
