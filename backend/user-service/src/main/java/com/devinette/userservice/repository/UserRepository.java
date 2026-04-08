package com.devinette.userservice.repository;

import com.devinette.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {   // String, plus Long

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    Optional<User> findByPseudo(String pseudo);
    boolean existsByPseudo(String pseudo);
}