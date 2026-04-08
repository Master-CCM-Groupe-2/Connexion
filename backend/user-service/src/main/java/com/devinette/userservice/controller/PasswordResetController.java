package com.devinette.userservice.controller;

import com.devinette.userservice.service.PasswordResetService;
import com.devinette.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/password-reset")
public class PasswordResetController {

    @Autowired
    private PasswordResetService passwordResetService;

    @Autowired
    private UserService userService;

    @PostMapping("/request")
    public ResponseEntity<?> requestPasswordReset(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email requis"));
        }

        // Réponse identique que l'email existe ou non (sécurité)
        passwordResetService.createPasswordResetRequest(email);

        return ResponseEntity.ok(Map.of(
            "message", "Si cet email est enregistré, vous recevrez un lien de réinitialisation"
        ));
    }

    @GetMapping("/validate/{token}")
    public ResponseEntity<?> validateToken(@PathVariable String token) {
        boolean isValid = passwordResetService.validateToken(token).isPresent();

        if (isValid) {
            return ResponseEntity.ok(Map.of(
                "valid",   true,
                "message", "Token valide"
            ));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "valid", false,
                    "error", "Token invalide ou expiré"
                ));
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token       = request.get("token");
        String newPassword = request.get("newPassword");

        if (token == null || newPassword == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Token et nouveau mot de passe requis"));
        }

        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Le mot de passe doit contenir au moins 8 caractères"));
        }

        boolean success = passwordResetService.resetPassword(token, newPassword);

        if (success) {
            return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès"));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Token invalide ou expiré"));
    }
}