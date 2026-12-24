package com.eventPro.eventPro.security;

import com.eventPro.eventPro.model.enums.RoleUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

// Acces au JWT de la requete courante
public final class SecurityUtils {

    // si un token porte plusieurs roles metier, le plus eleve l'emporte
    private static final List<RoleUser> PRIORITE =
            List.of(RoleUser.ADMIN, RoleUser.ORGANISATEUR, RoleUser.AGENT_CONTROLE, RoleUser.CLIENT);

    private SecurityUtils() {}

    public static Jwt getCurrentJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken();
        }
        throw new AuthenticationCredentialsNotFoundException("Aucun JWT dans le contexte de securite");
    }

    // identifiant Keycloak de l'utilisateur connecte (claim "sub")
    public static UUID getCurrentKeycloakId() {
        return UUID.fromString(getCurrentJwt().getSubject());
    }

    // role metier de l'utilisateur connecte (venant des autorites ROLE_* posees par le converter)
    public static RoleUser getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new AuthenticationCredentialsNotFoundException("Utilisateur non authentifie");
        }
        Set<String> autorites = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return PRIORITE.stream()
                .filter(r -> autorites.contains("ROLE_" + r.name()))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Aucun role metier dans le token"));
    }
}