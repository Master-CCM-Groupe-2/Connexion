package com.devinette.userservice.repository;

import com.devinette.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Recherche un utilisateur par e-mail
    Optional<User> findByEmail(String email);

    // Vérifie si un email existe déjà
    boolean existsByEmail(String email);
}
