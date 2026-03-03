variable "project_id" {
  description = "GCP project ID"
  type        = string
  default     = "userservice-489114"
}

variable "region" {
  description = "GCP region"
  type        = string
  default     = "europe-west1"
}

variable "github_repo" {
  description = "GitHub repo au format owner/repo (ex: johndoe/user-service)"
  type        = string
}

variable "db_password" {
  description = "Mot de passe PostgreSQL pour appuser"
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "Clé secrète JWT (min 256 bits) — générer : openssl rand -base64 64"
  type        = string
  sensitive   = true
}

variable "google_client_id" {
  description = "Google OAuth Client ID (xxxxx.apps.googleusercontent.com)"
  type        = string
}

variable "jwt_expiration" {
  description = "Durée du JWT en ms (86400000 = 24h)"
  type        = string
  default     = "86400000"
}

variable "db_tier" {
  description = "Tier Cloud SQL (db-f1-micro=dev, db-g1-small=prod légère)"
  type        = string
  default     = "db-f1-micro"
}