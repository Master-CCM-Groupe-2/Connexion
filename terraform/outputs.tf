output "wif_provider" {
  value = google_iam_workload_identity_pool_provider.github_provider.name
}

output "wif_service_account" {
  value = google_service_account.github_actions_sa.email
}

output "artifact_registry_url" {
  value = "${var.region}-docker.pkg.dev/${var.project_id}/user-service"
}