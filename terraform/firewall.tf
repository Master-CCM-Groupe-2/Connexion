# Permet à GitHub Actions de SSH sur les VMs via IAP
# 35.235.240.0/20 = plage IP de l'IAP de Google
resource "google_compute_firewall" "allow_iap_ssh" {
  name    = "allow-iap-ssh-user-service"
  network = "vpc-groupe2"

  allow {
    protocol = "tcp"
    ports    = ["22"]
  }

  source_ranges = ["35.235.240.0/20"]
  target_tags   = ["backend-server", "frontend-server"]
}