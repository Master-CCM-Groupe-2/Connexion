package com.devinette.userservice.controller;

import com.devinette.userservice.model.User;
import com.devinette.userservice.request.LoginRequest;
import com.devinette.userservice.request.RegisterRequest;
import com.devinette.userservice.response.LoginResponse;
import com.devinette.userservice.util.JwtUtil;
import com.devinette.userservice.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        if (userService.emailExists(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cet email est déjà utilisé"));
        }

        if (userService.pseudoExists(request.getPseudo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ce pseudo est déjà utilisé"));
        }

        User savedUser = userService.registerUser(
            request.getPseudo(),
            request.getEmail(),
            request.getPassword(),
            "CONTRIBUTOR"   // rôle par défaut à l'inscription
        );

        String token = jwtUtil.generateToken(
            savedUser.getId(),
            savedUser.getEmail(),
            savedUser.getRole().getName()
        );

        savedUser.setPasswordHash(null);
        return ResponseEntity.ok(new LoginResponse(token, savedUser));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Optional<User> userOpt = userService.authenticateUser(
            loginRequest.getEmail(),
            loginRequest.getPassword()
        );

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Email ou mot de passe incorrect"));
        }

        User user = userOpt.get();

        String token = jwtUtil.generateToken(
            user.getId(),
            user.getEmail(),
            user.getRole().getName()
        );

        user.setPasswordHash(null);
        return ResponseEntity.ok(new LoginResponse(token, user));
    }

    // id est désormais un String (UUID)
    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable String id,
            @RequestBody Map<String, String> updatedData,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token manquant"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token invalide ou expiré"));
        }

        String tokenUserId = jwtUtil.extractUserId(token);
        String tokenRole   = jwtUtil.extractRole(token);

        if (!tokenUserId.equals(id) && !"ADMIN".equals(tokenRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Non autorisé"));
        }

        Optional<User> existingUserOpt = userService.findById(id);
        if (existingUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Utilisateur non trouvé"));
        }

        User user = existingUserOpt.get();

        // Seul un ADMIN peut changer le rôle
        if ("ADMIN".equals(tokenRole) && updatedData.get("role") != null) {
            userService.updateRole(user, updatedData.get("role"));
        }

        // Mise à jour du mot de passe si fourni
        if (updatedData.get("password") != null && !updatedData.get("password").isEmpty()) {
            userService.updatePassword(user, updatedData.get("password"));
        } else {
            userService.save(user);
        }

        user.setPasswordHash(null);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/verify-token")
    public ResponseEntity<?> verifyToken(
            @RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false));
        }

        String token = authHeader.substring(7);
        boolean isValid = jwtUtil.isTokenValid(token);

        if (isValid) {
            String userId = jwtUtil.extractUserId(token);
            String email  = jwtUtil.extractEmail(token);
            String role   = jwtUtil.extractRole(token);

            return ResponseEntity.ok(Map.of(
                "valid",  true,
                "userId", userId,
                "email",  email,
                "role",   role
            ));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("valid", false));
    }

    @GetMapping("/exists-email/{email}")
    public ResponseEntity<?> existsByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.emailExists(email));
    }
}