terraform {
  required_version = ">= 1.5"
  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 5.0"
    }
  }
  # Recommandé en équipe — décommenter après avoir créé le bucket manuellement :
  # backend "gcs" {
  #   bucket = "userservice-489114-tfstate"
  #   prefix = "terraform/state"
  # }
}

provider "google" {
  project = var.project_id
  region  = var.region
}

data "google_project" "project" {}