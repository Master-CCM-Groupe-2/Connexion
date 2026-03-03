# Cloud SQL PostgreSQL 15
# Spring crée automatiquement via ddl-auto: update :
#   - users (id, prenom, email, password, role)
#   - password_reset_tokens (id, userId, token, expiresAt, used, createdAt)

resource "google_sql_database_instance" "postgres" {
  name             = "user-service-db"
  database_version = "POSTGRES_15"
  region           = var.region
  deletion_protection = false   # Mettre true en production !

  settings {
    tier              = var.db_tier
    availability_type = "ZONAL"  # REGIONAL pour HA en prod

    backup_configuration {
      enabled    = true
      start_time = "03:00"
    }

    ip_configuration {
      # IP publique requise : Cloud Run se connecte via proxy Cloud SQL intégré
      ipv4_enabled = true
    }

    database_flags {
      name  = "max_connections"
      value = "100"
    }
  }

  depends_on = [google_project_service.apis]
}

resource "google_sql_database" "auth_db" {
  name     = "auth"
  instance = google_sql_database_instance.postgres.name
}

# Utilisateur dédié (pas le superuser postgres)
resource "google_sql_user" "app_user" {
  name     = "appuser"
  instance = google_sql_database_instance.postgres.name
  password = var.db_password
}