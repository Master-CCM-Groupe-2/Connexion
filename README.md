# 🔐 Documentation — User Service (Authentification)

## Sommaire

- [Vue d'ensemble](#vue-densemble)
- [Base URL](#base-url)
- [Authentification JWT](#authentification-jwt)
- [Endpoints](#endpoints)
  - [Inscription](#1-inscription)
  - [Connexion](#2-connexion)
  - [Connexion Google](#3-connexion-google)
  - [Vérifier un token](#4-vérifier-un-token)
  - [Modifier un utilisateur](#5-modifier-un-utilisateur)
  - [Vérifier si un email existe](#6-vérifier-si-un-email-existe)
  - [Demande de réinitialisation de mot de passe](#7-demande-de-réinitialisation-de-mot-de-passe)
  - [Valider un token de reset](#8-valider-un-token-de-reset)
  - [Réinitialiser le mot de passe](#9-réinitialiser-le-mot-de-passe)
- [Structure des objets](#structure-des-objets)
- [Utilisation depuis le frontend](#utilisation-depuis-le-frontend)
- [Rôles utilisateur](#rôles-utilisateur)
- [Codes d'erreur](#codes-derreur)

---

## Vue d'ensemble

Le User Service gère l'intégralité de l'authentification du projet :
- Inscription / Connexion classique (email + mot de passe)
- Connexion via Google (OAuth2)
- Gestion des tokens JWT
- Réinitialisation de mot de passe

Le backend tourne sur **Spring Boot 3** avec une base **MySQL (Cloud SQL)** sur GCP. La sécurité repose sur des **tokens JWT** à transmettre dans le header `Authorization` de chaque requête protégée.

---

## Base URL

| Environnement | URL |
|---|---|
| Production | `http://34.96.120.102` (via nginx) |
| Local | `http://localhost:8081` |

Toutes les routes sont préfixées par `/api`.

---

## Authentification JWT

Après une connexion réussie, le serveur retourne un **token JWT**. Ce token doit être transmis dans le header de toutes les requêtes qui nécessitent une identification :

```
Authorization: Bearer <token>
```

Le token contient les informations suivantes (décodables côté front) :

```json
{
  "userId": "uuid-de-l-utilisateur",
  "email": "user@example.com",
  "role": "CONTRIBUTOR",
  "exp": 1234567890
}
```

La durée de validité par défaut est de **24 heures** (`86400000 ms`).

---

## Endpoints

### 1. Inscription

**`POST /api/users/register`**

Crée un nouveau compte utilisateur avec le rôle `CONTRIBUTOR` par défaut.

**Body :**
```json
{
  "pseudo": "johndoe",
  "email": "john@example.com",
  "password": "motdepasse123"
}
```

**Réponse 200 :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "pseudo": "johndoe",
    "email": "john@example.com",
    "role": { "id": 1, "name": "CONTRIBUTOR" },
    "isDeleted": false,
    "createdAt": "2026-04-12T22:00:00"
  }
}
```

**Erreurs possibles :**
| Code | Message |
|---|---|
| 409 | `Cet email est déjà utilisé` |
| 409 | `Ce pseudo est déjà utilisé` |

---

### 2. Connexion

**`POST /api/users/login`**

**Body :**
```json
{
  "email": "john@example.com",
  "password": "motdepasse123"
}
```

**Réponse 200 :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "pseudo": "johndoe",
    "email": "john@example.com",
    "role": { "id": 1, "name": "CONTRIBUTOR" },
    "isDeleted": false,
    "createdAt": "2026-04-12T22:00:00"
  }
}
```

**Erreurs possibles :**
| Code | Message |
|---|---|
| 401 | `Email ou mot de passe incorrect` |

---

### 3. Connexion Google

**`POST /api/users/auth/google`**

Authentifie un utilisateur via un token Google OAuth2. Si l'email n'existe pas encore en base, un compte est créé automatiquement.

**Body :**
```json
{
  "idToken": "token-google-id-obtenu-via-sdk"
}
```

**Réponse 200 :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": { ... },
  "isNewUser": true
}
```

Le champ `isNewUser` indique si c'est la première connexion de cet utilisateur.

---

### 4. Vérifier un token

**`GET /api/users/verify-token`**

Permet de vérifier si le token JWT de l'utilisateur est toujours valide. Utile au chargement de l'application pour restaurer la session.

**Header requis :**
```
Authorization: Bearer <token>
```

**Réponse 200 :**
```json
{
  "valid": true,
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "john@example.com",
  "role": "CONTRIBUTOR"
}
```

**Réponse 401 :**
```json
{
  "valid": false
}
```

> ✅ C'est l'endpoint à appeler au démarrage de votre page pour vérifier si l'utilisateur est connecté, avant d'afficher votre contenu.

---

### 5. Modifier un utilisateur

**`PATCH /api/users/update/{id}`**

Modifie le mot de passe ou le rôle d'un utilisateur. Un utilisateur ne peut modifier que son propre compte. Seul un `ADMIN` peut modifier le rôle.

**Header requis :**
```
Authorization: Bearer <token>
```

**Body (tous les champs sont optionnels) :**
```json
{
  "password": "nouveaumotdepasse",
  "role": "ADMIN"
}
```

> ⚠️ Le champ `role` n'est pris en compte que si le token appartient à un `ADMIN`.

**Réponse 200 :** l'objet `User` mis à jour.

**Erreurs possibles :**
| Code | Message |
|---|---|
| 401 | `Token manquant` ou `Token invalide ou expiré` |
| 403 | `Non autorisé` |
| 404 | `Utilisateur non trouvé` |

---

### 6. Vérifier si un email existe

**`GET /api/users/exists-email/{email}`**

Retourne `true` ou `false`.

**Exemple :**
```
GET /api/users/exists-email/john@example.com
→ true
```

---

### 7. Demande de réinitialisation de mot de passe

**`POST /api/password-reset/request`**

**Body :**
```json
{
  "email": "john@example.com"
}
```

**Réponse 200 :**
```json
{
  "message": "Si cet email est enregistré, vous recevrez un lien de réinitialisation"
}
```

> La réponse est identique que l'email existe ou non, pour des raisons de sécurité.

---

### 8. Valider un token de reset

**`GET /api/password-reset/validate/{token}`**

Vérifie si un token de réinitialisation est encore valide (non expiré, non utilisé).

**Réponse 200 :**
```json
{
  "valid": true,
  "message": "Token valide"
}
```

**Réponse 400 :**
```json
{
  "valid": false,
  "error": "Token invalide ou expiré"
}
```

---

### 9. Réinitialiser le mot de passe

**`POST /api/password-reset/reset`**

**Body :**
```json
{
  "token": "token-recu-par-email",
  "newPassword": "nouveaumotdepasse"
}
```

**Réponse 200 :**
```json
{
  "message": "Mot de passe réinitialisé avec succès"
}
```

---

## Structure des objets

### Objet `User`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "pseudo": "johndoe",
  "email": "john@example.com",
  "passwordHash": null,
  "role": {
    "id": 1,
    "name": "CONTRIBUTOR"
  },
  "isDeleted": false,
  "createdAt": "2026-04-12T22:00:00"
}
```

> ⚠️ `passwordHash` est toujours `null` dans les réponses API, il n'est jamais exposé.

> ⚠️ `id` est un **UUID** (string), pas un entier.

---

## Utilisation depuis le frontend

### Récupérer l'utilisateur connecté

Le token et l'utilisateur sont stockés dans le `localStorage` après connexion :

```js
const token = localStorage.getItem('token')
const user = JSON.parse(localStorage.getItem('user'))

console.log(user.pseudo)       // "johndoe"
console.log(user.role.name)    // "CONTRIBUTOR" ou "ADMIN"
console.log(user.id)           // UUID
```

### Faire une requête authentifiée

```js
const token = localStorage.getItem('token')

const response = await fetch('/api/votre-endpoint', {
  method: 'GET',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  }
})
```

### Vérifier la session au chargement

```js
const token = localStorage.getItem('token')

if (token) {
  const res = await fetch('/api/users/verify-token', {
    headers: { 'Authorization': `Bearer ${token}` }
  })
  const data = await res.json()

  if (data.valid) {
    // Utilisateur connecté
    console.log(data.userId, data.role)
  } else {
    // Token expiré, rediriger vers login
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
}
```

### Déconnecter un utilisateur

Il n'y a pas d'endpoint de logout côté serveur (les tokens JWT sont stateless). Il suffit de supprimer les données du localStorage :

```js
localStorage.removeItem('token')
localStorage.removeItem('user')
// Puis rediriger vers la page de connexion
```

---

## Rôles utilisateur

| Rôle | Description |
|---|---|
| `CONTRIBUTOR` | Rôle par défaut à l'inscription. Accès standard. |
| `ADMIN` | Accès complet. Peut modifier le rôle des autres utilisateurs. |

Pour vérifier le rôle dans votre code :

```js
const user = JSON.parse(localStorage.getItem('user'))

if (user.role.name === 'ADMIN') {
  // afficher les fonctionnalités admin
}
```

---

## Codes d'erreur

| Code HTTP | Signification |
|---|---|
| 200 | Succès |
| 400 | Données invalides (champ manquant, mot de passe trop court…) |
| 401 | Non authentifié (token absent, invalide ou expiré) |
| 403 | Accès refusé (pas les droits suffisants) |
| 404 | Ressource non trouvée |
| 409 | Conflit (email ou pseudo déjà utilisé) |
| 500 | Erreur serveur |

Toutes les erreurs retournent un objet JSON de la forme :

```json
{
  "error": "Message d'erreur lisible"
}
```
