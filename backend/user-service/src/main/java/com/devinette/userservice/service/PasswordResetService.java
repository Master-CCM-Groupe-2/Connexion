package com.devinette.userservice.service;

import com.devinette.userservice.model.PasswordResetToken;
import com.devinette.userservice.model.User;
import com.devinette.userservice.repository.PasswordResetTokenRepository;
import com.devinette.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int TOKEN_EXPIRATION_HOURS = 1; // Token valide 1 heure
    private static final int TOKEN_LENGTH = 32; // 32 bytes = 256 bits

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    // @Autowired
    // private EmailServiceClient emailServiceClient;

    @Autowired
    private UserService userService;

    @Value("${frontend.url:http://localhost:5173}")
    private String frontendUrl;

    /**
     * Génère un token de réinitialisation cryptographiquement sécurisé
     */
    private String generateSecureToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[TOKEN_LENGTH];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Crée une demande de réinitialisation de mot de passe
     * 
     * @param email Email de l'utilisateur
     * @return true si la demande a été créée avec succès
     */
    @Transactional
    public boolean createPasswordResetRequest(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            // Pour la sécurité, ne pas révéler si l'email existe ou non
            logger.info("Password reset requested for non-existent email: {}", email);
            return false;
        }

        User user = userOpt.get();

        // Supprime les anciens tokens de cet utilisateur
        tokenRepository.deleteByUserId(user.getId());

        // Génère un nouveau token
        String token = generateSecureToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(TOKEN_EXPIRATION_HOURS);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(user.getId());
        resetToken.setToken(token);
        resetToken.setExpiresAt(expiresAt);
        resetToken.setUsed(false);
        resetToken.setCreatedAt(LocalDateTime.now());

        tokenRepository.save(resetToken);

        // Envoie l'email via email-service
        // emailServiceClient.sendPasswordReset(email, token, frontendUrl);

        logger.info("Password reset token created for user: {}", email);
        return true;
    }

    /**
     * Vérifie si un token est valide
     * 
     * @param token Le token à vérifier
     * @return Optional contenant le token s'il est valide
     */
    public Optional<PasswordResetToken> validateToken(String token) {
        Optional<PasswordResetToken> tokenOpt = tokenRepository.findByToken(token);
        
        if (tokenOpt.isEmpty()) {
            logger.warn("Invalid token attempted: {}", token);
            return Optional.empty();
        }

        PasswordResetToken resetToken = tokenOpt.get();
        
        if (!resetToken.isValid()) {
            logger.warn("Expired or used token attempted: {}", token);
            return Optional.empty();
        }

        return Optional.of(resetToken);
    }

    /**
     * Réinitialise le mot de passe avec un token valide
     * 
     * @param token Token de réinitialisation
     * @param newPassword Nouveau mot de passe
     * @return true si la réinitialisation a réussi
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> tokenOpt = validateToken(token);
        
        if (tokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = tokenOpt.get();
        Optional<User> userOpt = userRepository.findById(resetToken.getUserId());

        if (userOpt.isEmpty()) {
            logger.error("User not found for valid token: {}", token);
            return false;
        }

        User user = userOpt.get();
        
        // Met à jour le mot de passe (sera hashé dans UserService)
        userService.updatePassword(user, newPassword);

        // Marque le token comme utilisé
        resetToken.markAsUsed();
        tokenRepository.save(resetToken);

        // Supprime tous les autres tokens de cet utilisateur
        tokenRepository.deleteByUserId(user.getId());

        logger.info("Password successfully reset for user: {}", user.getEmail());
        return true;
    }

    /**
     * Nettoie les tokens expirés (à appeler périodiquement)
     */
    @Transactional
    public void cleanExpiredTokens() {
        tokenRepository.deleteExpiredTokens(LocalDateTime.now());
        logger.info("Expired password reset tokens cleaned");
    }
}