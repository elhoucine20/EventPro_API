package com.eventPro.eventPro.service;

import com.eventPro.eventPro.model.*;
import com.eventPro.eventPro.model.enums.RoleUser;
import com.eventPro.eventPro.repository.UserRepository;
import com.eventPro.eventPro.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.UUID;

// Fait le lien entre un compte Keycloak (claim "sub") et un utilisateur local (table users).
// La ligne locale est creee a la premiere requete authentifiee ("provisioning paresseux").
@Service
@RequiredArgsConstructor
public class UserProvisioningService {

    private final UserRepository userRepository;

    // id : de la base (cle des relations) ; email et role : du token (Keycloak = source de verite)
    public AuthenticatedUser getOrCreate(Jwt jwt, RoleUser role) {
        UUID keycloakId = UUID.fromString(jwt.getSubject());
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> creerOuRelire(jwt, keycloakId, role));
        return new AuthenticatedUser(user.getId(), user.getEmail(), role);
    }

    private User creerOuRelire(Jwt jwt, UUID keycloakId, RoleUser role) {
        try {
            return userRepository.save(construire(jwt, keycloakId, role));
        } catch (DataIntegrityViolationException e) {
            // une requete concurrente vient de creer la meme ligne : on la relit
            return userRepository.findByKeycloakId(keycloakId).orElseThrow(() -> e);
        }
    }

    private User construire(Jwt jwt, UUID keycloakId, RoleUser role) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new AccessDeniedException("Token sans email");
        }
        email = email.trim().toLowerCase();
        String name = jwt.getClaimAsString("name");
        if (name == null || name.isBlank()) {
            name = jwt.getClaimAsString("preferred_username");
        }

        return switch (role) {
            case ADMIN -> Administrateur.builder()
                    .keycloakId(keycloakId).name(name).email(email).role(role).build();
            case AGENT_CONTROLE -> AgentControle.builder()
                    .keycloakId(keycloakId).name(name).email(email).role(role).build();
            case ORGANISATEUR -> Organisateur.builder()
                    .keycloakId(keycloakId).name(name).email(email).role(role)
                    .nomOrganisation(jwt.getClaimAsString("nomOrganisation")).build();
            case CLIENT -> Client.builder()
                    .keycloakId(keycloakId).name(name).email(email).role(role)
                    .phone(jwt.getClaimAsString("telephone")).build();
        };
    }
}