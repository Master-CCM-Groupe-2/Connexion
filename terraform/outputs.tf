output "wif_provider" {
  description = "→ GitHub Secret : WIF_PROVIDER"
  value       = google_iam_workload_identity_pool_provider.github_provider.name
}

output "wif_service_account" {
  description = "→ GitHub Secret : WIF_SERVICE_ACCOUNT"
  value       = google_service_account.github_actions_sa.email
}

output "cloud_run_service_account" {
  description = "→ GitHub Secret : CLOUD_RUN_SA"
  value       = google_service_account.cloud_run_sa.email
}

output "cloud_sql_connection_name" {
  description = "→ GitHub Secret : CLOUD_SQL_CONNECTION_NAME"
  value       = google_sql_database_instance.postgres.connection_name
}

output "spring_datasource_url" {
  description = "→ GitHub Secret : SPRING_DATASOURCE_URL"
  value       = "jdbc:postgresql:///auth?cloudSqlInstance=${google_sql_database_instance.postgres.connection_name}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
}

output "artifact_registry_url" {
  value = "${var.region}-docker.pkg.dev/${var.project_id}/user-service"
}