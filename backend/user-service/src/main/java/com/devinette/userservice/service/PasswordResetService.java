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

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class PasswordResetService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int TOKEN_EXPIRATION_HOURS = 1;
    private static final int TOKEN_LENGTH = 32;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private JavaMailSender mailSender;


    @Value("${frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${mail.from:noreply@quoitidien.cloud}")
    private String mailFrom;

    private String generateSecureToken() {
        byte[] bytes = new byte[TOKEN_LENGTH];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void sendPasswordResetEmail(String toEmail, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(toEmail);
            message.setSubject("Réinitialisation de votre mot de passe");
            message.setText(
                "Bonjour,\n\n" +
                "Vous avez demandé une réinitialisation de mot de passe.\n\n" +
                "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" +
                frontendUrl + "?token=" + token + "\n\n" +
                "Ce lien est valable 1 heure.\n\n" +
                "Si vous n'avez pas fait cette demande, ignorez cet email.\n\n" +
                "L'équipe CCM"
            );
            mailSender.send(message);
            logger.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            // On ne propage pas l'erreur — le token est déjà créé
        }
    }

    @Transactional
    public boolean createPasswordResetRequest(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            logger.info("Password reset requested for non-existent email: {}", email);
            return false;
        }

        User user = userOpt.get();

        // userId est maintenant un String (UUID CHAR(36))
        tokenRepository.deleteByUserId(user.getId());

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(user.getId());          // String, plus Long
        resetToken.setToken(generateSecureToken());
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(TOKEN_EXPIRATION_HOURS));
        resetToken.setUsed(false);
        resetToken.setCreatedAt(LocalDateTime.now());

        tokenRepository.save(resetToken);

        sendPasswordResetEmail(email, resetToken.getToken());

        logger.info("Password reset token created for user: {}", email);
        return true;
    }

    public Optional<PasswordResetToken> validateToken(String token) {
        return tokenRepository.findByToken(token)
            .filter(t -> {
                if (!t.isValid()) {
                    logger.warn("Expired or used token attempted: {}", token);
                    return false;
                }
                return true;
            });
    }

    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> tokenOpt = validateToken(token);

        if (tokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = tokenOpt.get();

        // findById attend désormais un String
        Optional<User> userOpt = userRepository.findById(resetToken.getUserId());

        if (userOpt.isEmpty()) {
            logger.error("User not found for valid token: {}", token);
            return false;
        }

        userService.updatePassword(userOpt.get(), newPassword);

        resetToken.markAsUsed();
        tokenRepository.save(resetToken);
        tokenRepository.deleteByUserId(resetToken.getUserId());

        logger.info("Password successfully reset for user: {}", userOpt.get().getEmail());
        return true;
    }

    @Transactional
    public void cleanExpiredTokens() {
        tokenRepository.deleteExpiredTokens(LocalDateTime.now());
        logger.info("Expired password reset tokens cleaned");
    }
}