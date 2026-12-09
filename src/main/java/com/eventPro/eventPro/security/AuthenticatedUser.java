package com.eventPro.eventPro.security;

import com.eventPro.eventPro.model.enums.RoleUser;

import java.security.Principal;
import java.util.UUID;

// L'utilisateur connecte, reconstruit a partir du JWT (sans acces a la base)
public record AuthenticatedUser(UUID id, String email, RoleUser role) implements Principal {

    // Spring Security appelle getName() pour "le nom" de l'utilisateur : on retourne l'email
    @Override
    public String getName() {
        return email;
    }

    // raccourci utilise par les services pour les controles de propriete
    public boolean isAdmin(){
        return role == RoleUser.ADMIN;
    }

}
