package com.devinette.userservice.repository;

import com.devinette.userservice.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // Trouve un token par sa valeur
    Optional<PasswordResetToken> findByToken(String token);

    // Trouve un token valide pour un utilisateur
    @Query("SELECT t FROM PasswordResetToken t WHERE t.userId = :userId AND t.used = false AND t.expiresAt > :now")
    Optional<PasswordResetToken> findValidTokenByUserId(Long userId, LocalDateTime now);

    // Supprime tous les tokens d'un utilisateur
    @Transactional
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.userId = :userId")
    void deleteByUserId(Long userId);

    // Nettoie les tokens expirés (à appeler périodiquement)
    @Transactional
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.expiresAt < :now OR t.used = true")
    void deleteExpiredTokens(LocalDateTime now);
}