package com.devinette.userservice.controller;

import com.devinette.userservice.model.User;
import com.devinette.userservice.service.GoogleAuthService;
import com.devinette.userservice.service.UserService;
import com.devinette.userservice.util.JwtUtil;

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

    @PostMapping("/google")
    public ResponseEntity<?> authenticateWithGoogle(@RequestBody Map<String, String> request) {
        String idToken = request.get("idToken");

        if (idToken == null || idToken.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Token Google requis"));
        }

        try {
            Map<String, Object> googleUserInfo = googleAuthService.verifyGoogleToken(idToken);

            if (googleUserInfo == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Token Google invalide"));
            }

            String email  = (String) googleUserInfo.get("email");
            String prenom = (String) googleUserInfo.get("given_name");   // conservé pour affichage
            String nom    = (String) googleUserInfo.get("family_name");

            Optional<User> existingUserOpt = userService.findByEmail(email);

            User user;
            boolean isNewUser = false;

            if (existingUserOpt.isPresent()) {
                user = existingUserOpt.get();
                userService.save(user);
            } else {
                // Pseudo = prénom + première lettre du nom pour limiter les conflits
                String basePseudo = buildPseudo(prenom, nom);
                String pseudo     = userService.generateUniquePseudo(basePseudo);

                user = userService.registerUser(
                    pseudo,
                    email,
                    generateRandomPassword(),
                    "CONTRIBUTOR"
                );
                isNewUser = true;
            }

            String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole().getName()
            );

            user.setPasswordHash(null);

            return ResponseEntity.ok(Map.of(
                "token",     token,
                "user",      user,
                "isNewUser", isNewUser
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'authentification Google"));
        }
    }

    private String buildPseudo(String prenom, String nom) {
        String p = prenom != null ? prenom : "user";
        String n = (nom != null && !nom.isEmpty()) ? nom.substring(0, 1) : "";
        return (p + n).toLowerCase().replaceAll("[^a-z0-9]", "");
    }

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