package com.eventPro.eventPro.model;

import com.eventPro.eventPro.model.enums.RoleUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "users")
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;

    @Column(nullable = false)
    protected String name;

    @Column(unique = true , nullable = false)
    protected String email ;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RoleUser role;

    // Identifiant Keycloak (claim "sub" du JWT) : lien entre le compte Keycloak et cette ligne.
    // nullable : les anciens utilisateurs locaux n'en ont pas ; unique : un compte Keycloak = une seule ligne
    @Column(name = "keycloak_id", unique = true)
    protected UUID keycloakId;
}
