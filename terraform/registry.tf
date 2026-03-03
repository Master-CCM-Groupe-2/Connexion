resource "google_artifact_registry_repository" "user_service" {
  location      = var.region
  repository_id = "user-service"
  description   = "Images Docker pour le user-service"
  format        = "DOCKER"
  depends_on    = [google_project_service.apis]
}