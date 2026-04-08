package com.devinette.userservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "User")
@Getter @Setter
public class User {

    @Id
    @UuidGenerator                          // Génère un UUID v4 côté Java
    @Column(name = "Id", columnDefinition = "CHAR(36)")
    private String id;

    @Column(name = "Pseudo", nullable = false, unique = true, length = 50)
    private String pseudo;

    @Column(name = "Email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "PasswordHash", nullable = false, length = 255)
    private String passwordHash;            // Renommé pour coller au schéma

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "RoleId", nullable = false)
    private Role role;

    @Column(name = "IsDeleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}