package com.devinette.userservice.service;

import com.devinette.userservice.model.User;
import com.devinette.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Enregistre un utilisateur avec mot de passe hashé
     */
    public User registerUser(User user) {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        return userRepository.save(user);
    }

    /**
     * Vérifie si un email existe
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Authentifie un utilisateur
     */
    public Optional<User> authenticateUser(String email, String rawPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        
        User user = userOpt.get();
        boolean passwordMatches = passwordEncoder.matches(rawPassword, user.getPassword());
        
        if (!passwordMatches) {
            return Optional.empty();
        }
        
        return Optional.of(user);
    }

    /**
     * Met à jour le mot de passe
     */
    public void updatePassword(User user, String newPassword) {
        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedPassword);
        userRepository.save(user);
    }

    /**
     * Trouve un utilisateur par ID
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Trouve un utilisateur par email
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Sauvegarde un utilisateur
     */
    public User save(User user) {
        return userRepository.save(user);
    }

    // NOUVEAU : Pour la synchronisation initiale
    public List<User> findAll() {
        return userRepository.findAll();
    }
}