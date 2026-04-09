variable "project_id" {
  type    = string
  default = "praxis-water-483814-e1"
}

variable "region" {
  type    = string
  default = "europe-west1"
}

variable "zone" {
  type    = string
  default = "europe-west1-b"
}

variable "github_repo" {
  description = "owner/repo GitHub"
  type        = string
}

variable "google_client_id" {
  type      = string
  sensitive = true
}

variable "jwt_secret" {
  type      = string
  sensitive = true
}