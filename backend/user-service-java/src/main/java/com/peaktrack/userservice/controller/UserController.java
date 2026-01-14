package com.peaktrack.userservice.controller;

import com.peaktrack.userservice.model.User;
import com.peaktrack.userservice.request.LoginRequest;
import com.peaktrack.userservice.response.LoginResponse;
import com.peaktrack.userservice.util.JwtUtil;
import com.peaktrack.userservice.service.UserService;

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

    @Autowired
    private EmailServiceClient emailServiceClient;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userService.emailExists(user.getEmail())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Cet email est déjà utilisé");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
        
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }

         // Enregistre avec mot de passe hashé
        User savedUser = userService.registerUser(user);

        
        String token = jwtUtil.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole());

        // NE RENVOIE PAS le mot de passe hashé
        savedUser.setPassword(null);
        
        return ResponseEntity.ok(new LoginResponse(token, savedUser));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Optional<User> userOpt = userService.authenticateUser(
            loginRequest.getEmail(), 
            loginRequest.getPassword()
        );

        if (userOpt.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Email ou mot de passe incorrect");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        User user = userOpt.get();

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        
        // NE RENVOIE PAS le mot de passe hashé
        user.setPassword(null);
        
        return ResponseEntity.ok(new LoginResponse(token, user));
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedData, @RequestHeader(value = "Authorization", required = false) String authHeader) {

        // Vérifie le token JWT
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token manquant"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token invalide ou expiré"));
        }

        Long tokenUserId = jwtUtil.extractUserId(token);
        String tokenRole = jwtUtil.extractRole(token);
        if (!tokenUserId.equals(id) && !"ADMIN".equals(tokenRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Non autorisé"));
        }

        Optional<User> existingUserOpt = userService.findById(id);

        if (existingUserOpt.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Utilisateur non trouvé");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        User user = existingUserOpt.get();

        if ("ADMIN".equals(tokenRole) && updatedData.getRole() != null) {
            user.setRole(updatedData.getRole());
        }

        // Si le mot de passe est fourni, le hasher
        if (updatedData.getPassword() != null && !updatedData.getPassword().isEmpty()) {
            userService.updatePassword(user, updatedData.getPassword());
        } else {
            userService.save(user);
        }

        // NE RENVOIE PAS le mot de passe hashé
        user.setPassword(null);
        
        return ResponseEntity.ok(user);
    }

    /**
     * VÉRIFIER le token (pour le guard Angular)
     */
    @GetMapping("/verify-token")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false));
        }

        String token = authHeader.substring(7);
        boolean isValid = jwtUtil.isTokenValid(token);

        if (isValid) {
            Long userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);
            
            return ResponseEntity.ok(Map.of(
                "valid", true,
                "userId", userId,
                "email", email,
                "role", role
            ));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("valid", false));
    }

    @GetMapping("/exists-email/{email}")
    public ResponseEntity<?> existsByEmail(@PathVariable String email) {
        boolean exists = userService.emailExists(email);
        return ResponseEntity.ok(exists);
    }
}
