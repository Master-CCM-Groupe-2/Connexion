#!/bin/bash

# Script pour générer et afficher les secrets nécessaires

echo "=========================================="
echo "  GÉNÉRATION DES SECRETS"
echo "=========================================="
echo ""

# Générer JWT_SECRET
echo "📝 JWT_SECRET (copie ce secret dans GitHub et .env) :"
JWT_SECRET=$(openssl rand -base64 64 | tr -d '\n')
echo "$JWT_SECRET"
echo ""

# Instructions pour les autres secrets
echo "=========================================="
echo "  AUTRES SECRETS À CONFIGURER"
echo "=========================================="
echo ""

echo "🔐 Secrets à ajouter dans GitHub (Settings > Secrets > Actions) :"
echo ""
echo "1. GCP_PROJECT_ID"
echo "   Ton ID de projet GCP"
echo ""
echo "2. GCP_SA_KEY"
echo "   La clé JSON du service account (voir README pour la générer)"
echo ""
echo "3. SPRING_DATASOURCE_URL"
echo "   Pour Cloud SQL : jdbc:postgresql:///auth?cloudSqlInstance=PROJECT:REGION:INSTANCE&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
echo ""
echo "4. SPRING_DATASOURCE_USERNAME"
echo "   Username PostgreSQL (ex: postgres)"
echo ""
echo "5. SPRING_DATASOURCE_PASSWORD"
echo "   Password PostgreSQL (celui que tu as défini)"
echo ""
echo "6. JWT_SECRET"
echo "   $JWT_SECRET"
echo ""
echo "7. JWT_EXPIRATION"
echo "   86400000  (24 heures en millisecondes)"
echo ""
echo "8. GOOGLE_CLIENT_ID"
echo "   Récupérer sur https://console.cloud.google.com/apis/credentials"
echo "   Format : xxxxx-xxxxx.apps.googleusercontent.com"
echo ""

echo "=========================================="
echo "  FICHIER .env LOCAL"
echo "=========================================="
echo ""
echo "Copie ce contenu dans un fichier .env à la racine du projet :"
echo ""

cat << EOF
# DATABASE
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/auth
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=root

# JWT
JWT_SECRET=$JWT_SECRET
JWT_EXPIRATION=86400000

# GOOGLE OAUTH
GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com

# SERVER
SERVER_PORT=8081

# GCP (pour info)
GCP_PROJECT_ID=praxis-water-483814-e1
GCP_REGION=europe-west1

# FRONTEND
FRONTEND_URL=http://localhost:5173
EOF

echo ""
echo "=========================================="
echo "  N'oublie pas de :"
echo "=========================================="
echo "1. Mettre le GOOGLE_CLIENT_ID aussi dans frontend/auth-front/src/App.vue"
echo "2. Ne JAMAIS commit le fichier .env"
echo "3. Configurer tous les secrets dans GitHub Actions"
echo ""