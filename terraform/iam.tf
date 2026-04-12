# SA utilisé par GitHub Actions pour la CI/CD
resource "google_service_account" "github_actions_sa" {
  account_id   = "github-actions-user-svc"
  display_name = "GitHub Actions - User Service CI/CD"
}

# Peut pousser des images Docker
resource "google_project_iam_member" "github_ar_writer" {
  project = var.project_id
  role    = "roles/artifactregistry.writer"
  member  = "serviceAccount:${google_service_account.github_actions_sa.email}"
}

# Peut se connecter aux VMs via OS Login / IAP
resource "google_project_iam_member" "github_iap_tunnel" {
  project = var.project_id
  role    = "roles/iap.tunnelResourceAccessor"
  member  = "serviceAccount:${google_service_account.github_actions_sa.email}"
}

resource "google_project_iam_member" "github_oslogin" {
  project = var.project_id
  role    = "roles/compute.osLogin"
  member  = "serviceAccount:${google_service_account.github_actions_sa.email}"
}

resource "google_project_iam_member" "github_compute_admin" {
  project = var.project_id
  role    = "roles/compute.instanceAdmin.v1"
  member  = "serviceAccount:${google_service_account.github_actions_sa.email}"
}

# Permet à la VM backend de lire les images depuis Artifact Registry
resource "google_project_iam_member" "microservice_ar_reader" {
  project = var.project_id
  role    = "roles/artifactregistry.reader"
  member  = "serviceAccount:microservice-service-account@praxis-water-483814-e1.iam.gserviceaccount.com"
}

resource "google_service_account_iam_member" "github_actAs_compute_sa" {
  service_account_id = "projects/praxis-water-483814-e1/serviceAccounts/microservice-service-account@praxis-water-483814-e1.iam.gserviceaccount.com"
  role               = "roles/iam.serviceAccountUser"
  member             = "serviceAccount:${google_service_account.github_actions_sa.email}"
}

# Workload Identity Federation
resource "google_iam_workload_identity_pool" "github_pool" {
  workload_identity_pool_id = "github-user-svc-pool"
  display_name              = "GitHub WIF - User Service"
}

resource "google_iam_workload_identity_pool_provider" "github_provider" {
  workload_identity_pool_id          = google_iam_workload_identity_pool.github_pool.workload_identity_pool_id
  workload_identity_pool_provider_id = "github-provider"

  attribute_mapping = {
    "google.subject"       = "assertion.sub"
    "attribute.repository" = "assertion.repository"
  }

  attribute_condition = "attribute.repository == '${var.github_repo}'"

  oidc {
    issuer_uri = "https://token.actions.githubusercontent.com"
  }
}

resource "google_service_account_iam_member" "github_wif_binding" {
  service_account_id = google_service_account.github_actions_sa.name
  role               = "roles/iam.workloadIdentityUser"
  member             = "principalSet://iam.googleapis.com/${google_iam_workload_identity_pool.github_pool.name}/attribute.repository/${var.github_repo}"
}