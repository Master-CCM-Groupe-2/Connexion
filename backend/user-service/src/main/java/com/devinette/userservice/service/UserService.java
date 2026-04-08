package com.devinette.userservice.service;

import com.devinette.userservice.model.Role;
import com.devinette.userservice.model.User;
import com.devinette.userservice.repository.RoleRepository;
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
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Enregistre un utilisateur avec mot de passe hashé et rôle résolu depuis la BDD.
     */
    public User registerUser(String pseudo, String email, String rawPassword, String roleName) {
        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new RuntimeException("Rôle introuvable : " + roleName));

        User user = new User();
        user.setPseudo(pseudo);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setIsDeleted(false);

        return userRepository.save(user);
    }

    /**
     * Authentifie un utilisateur (email + mot de passe brut).
     */
    public Optional<User> authenticateUser(String email, String rawPassword) {
        return userRepository.findByEmail(email)
            .filter(u -> !u.getIsDeleted())
            .filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()));
    }

    /**
     * Met à jour le mot de passe (hash + sauvegarde).
     */
    public void updatePassword(User user, String newRawPassword) {
        user.setPasswordHash(passwordEncoder.encode(newRawPassword));
        userRepository.save(user);
    }

    /**
     * Met à jour le rôle d'un utilisateur (ADMIN uniquement).
     */
    public void updateRole(User user, String roleName) {
        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new RuntimeException("Rôle introuvable : " + roleName));
        user.setRole(role);
        userRepository.save(user);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean pseudoExists(String pseudo) {
        return userRepository.existsByPseudo(pseudo);
    }

    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Génère un pseudo unique en ajoutant un suffixe numérique si nécessaire.
     * Ex : "johnd" → "johnd2" → "johnd3"
     */
    public String generateUniquePseudo(String basePseudo) {
        if (!userRepository.existsByPseudo(basePseudo)) {
            return basePseudo;
        }
        int suffix = 2;
        while (userRepository.existsByPseudo(basePseudo + suffix)) {
            suffix++;
        }
        return basePseudo + suffix;
    }
}