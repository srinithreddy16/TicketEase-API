package com.ticketease.model;

import com.ticketease.model.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * User entity. Fields: id (PK), username (unique), password (store BCrypt hashes only;
 * encode in application code before save), role (USER or ADMIN, default USER).
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // We use @GeneratedValue to automatically generate unique primary key values
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING) // Store the enum name as a STRING in the database. // “Hibernate, keep my database schema in sync with my entities without deleting my data.”
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.USER;
}
