package com.peaktrack.userservice.controller;

import com.peaktrack.userservice.model.User;
import com.peaktrack.userservice.service.GoogleAuthService;
import com.peaktrack.userservice.service.UserService;
import com.peaktrack.userservice.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users/auth")
public class GoogleAuthController {

    @Autowired
    private GoogleAuthService googleAuthService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Authentification via Google OAuth
     * POST /api/users/auth/google
     * Body: { "idToken": "eyJhbGc..." }
     */
    @PostMapping("/google")
    public ResponseEntity<?> authenticateWithGoogle(@RequestBody Map<String, String> request) {
        String idToken = request.get("idToken");

        if (idToken == null || idToken.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Token Google requis"));
        }

        try {
            // Vérifie le token Google et récupère les infos utilisateur
            Map<String, Object> googleUserInfo = googleAuthService.verifyGoogleToken(idToken);

            if (googleUserInfo == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Token Google invalide"));
            }

            // Récupère les informations de Google
            String email = (String) googleUserInfo.get("email");
            String prenom = (String) googleUserInfo.get("given_name");
            String nom = (String) googleUserInfo.get("family_name");
            String pictureUrl = (String) googleUserInfo.get("picture");
            String googleId = (String) googleUserInfo.get("sub"); // ID unique Google

            // Vérifie si l'utilisateur existe déjà
            Optional<User> existingUserOpt = userService.findByEmail(email);

            User user;
            boolean isNewUser = false;

            if (existingUserOpt.isPresent()) {
                // Utilisateur existant : mise à jour des infos Google
                user = existingUserOpt.get();
                
                // On pourrait mettre à jour la photo de profil ici si besoin
                // user.setProfilePicture(pictureUrl);
                
                userService.save(user);
            } else {
                // Nouvel utilisateur : création du compte
                user = new User();
                user.setEmail(email);
                user.setPrenom(prenom);
                
                // Mot de passe aléatoire (ne sera jamais utilisé car connexion Google)
                user.setPassword(generateRandomPassword());
                user.setRole("USER");
                user.setNewsletter(true); // Demander plus tard
                
                // Sauvegarde
                user = userService.registerUser(user);
                isNewUser = true;

            }

            // Génère le JWT pour la session
            String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());

            // Nettoie le mot de passe avant de renvoyer
            user.setPassword(null);

            // Retourne la réponse avec indication si c'est un nouveau compte
            Map<String, Object> response = Map.of(
                "token", token,
                "user", user,
                "isNewUser", isNewUser
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'authentification Google"));
        }
    }

    /**
     * Génère un mot de passe aléatoire sécurisé
     * (utilisé uniquement pour les comptes Google, ne sera jamais utilisé)
     */
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        java.security.SecureRandom random = new java.security.SecureRandom();
        
        for (int i = 0; i < 32; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
}