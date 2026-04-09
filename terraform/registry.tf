resource "google_artifact_registry_repository" "user_service" {
  location      = var.region
  repository_id = "user-service"
  format        = "DOCKER"
  description   = "Images Docker user-service"
}