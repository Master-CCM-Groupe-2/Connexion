# Les secrets sont montés directement dans Cloud Run via --set-secrets
# Jamais en clair dans les logs ni dans la console Cloud Run

resource "google_secret_manager_secret" "jwt_secret" {
  secret_id  = "jwt-secret"
  replication {
    auto {}
  }
  depends_on = [google_project_service.apis]
}

resource "google_secret_manager_secret_version" "jwt_secret_v1" {
  secret      = google_secret_manager_secret.jwt_secret.id
  secret_data = var.jwt_secret
}

resource "google_secret_manager_secret" "db_password" {
  secret_id  = "db-password"
  replication {
    auto {}
  }
  depends_on = [google_project_service.apis]
}

resource "google_secret_manager_secret_version" "db_password_v1" {
  secret      = google_secret_manager_secret.db_password.id
  secret_data = var.db_password
}

resource "google_secret_manager_secret" "google_client_id_secret" {
  secret_id  = "google-client-id"
  replication {
    auto {}
  }
  depends_on = [google_project_service.apis]
}

resource "google_secret_manager_secret_version" "google_client_id_v1" {
  secret      = google_secret_manager_secret.google_client_id_secret.id
  secret_data = var.google_client_id
}