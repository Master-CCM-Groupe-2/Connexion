terraform {
  required_version = ">= 1.5"
  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 5.0"
    }
  }

  # Ton state séparé — ne pas écraser celui du collègue
  # backend "gcs" {
  #   bucket = "bucket-projet-gcp-ccm-2026"
  #   prefix = "user-service/state"
  # }
}

provider "google" {
  project = var.project_id
  region  = var.region
}