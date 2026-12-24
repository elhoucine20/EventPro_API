package com.eventPro.eventPro.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Transforme le JWT Keycloak en Authentication Spring :
// realm_access.roles ["CLIENT"]  ->  autorite "ROLE_CLIENT"
@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    // seuls les roles metier sont retenus (on ignore offline_access, uma_authorization, default-roles-...)
    private static final Set<String> ROLES_METIER =
            Set.of("ADMIN", "ORGANISATEUR", "AGENT_CONTROLE", "CLIENT");

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // le nom du principal = sub (identifiant Keycloak de l'utilisateur)
        return new JwtAuthenticationToken(jwt, extraireRoles(jwt), jwt.getSubject());
    }

    private Collection<GrantedAuthority> extraireRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
            return List.of();   // pas de roles dans le token : aucune autorite
        }
        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(ROLES_METIER::contains)
                .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .toList();
    }
}