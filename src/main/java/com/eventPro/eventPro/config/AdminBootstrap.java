package com.eventPro.eventPro.config;

import com.eventPro.eventPro.model.Administrateur;
import com.eventPro.eventPro.model.AgentControle;
import com.eventPro.eventPro.model.enums.RoleUser;
import com.eventPro.eventPro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Cree le 1er ADMIN (et un AGENT optionnel) AU DEMARRAGE, uniquement en profil "prod".
// Les identifiants viennent des variables d'environnement (/etc/eventpro.env), jamais du code.
@Slf4j
@Component
@Profile("prod")
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // valeur par defaut vide : si la variable manque, l'application demarre quand meme (on saute la creation)
    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;
    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;
    @Value("${AGENT_EMAIL:}")
    private String agentEmail;
    @Value("${AGENT_PASSWORD:}")
    private String agentPassword;

    @Override
    public void run(String... args) {
        if (isUsable(adminEmail, adminPassword)) {
            String email = adminEmail.trim().toLowerCase(); // meme normalisation que le reste de l'app
            if (!userRepository.existsByEmail(email)) { // idempotent : pas de doublon au redemarrage
                userRepository.save(Administrateur.builder()
                        .name("Admin")
                        .email(email)
                        .password(passwordEncoder.encode(adminPassword)) // BCrypt, jamais en clair
                        .role(RoleUser.ADMIN)
                        .build());
                log.info("Admin cree : {}", email); // on log l'email, JAMAIS le mot de passe
            }
        } else {
            log.warn("ADMIN_EMAIL / ADMIN_PASSWORD absents ou invalides (min 8 caracteres) : aucun admin cree");
        }

        if (isUsable(agentEmail, agentPassword)) {
            String email = agentEmail.trim().toLowerCase();
            if (!userRepository.existsByEmail(email)) {
                userRepository.save(AgentControle.builder()
                        .name("Agent")
                        .email(email)
                        .password(passwordEncoder.encode(agentPassword))
                        .role(RoleUser.AGENT_CONTROLE)
                        .build());
                log.info("Agent cree : {}", email);
            }
        }
    }

    // email non vide + mot de passe d'au moins 8 caracteres
    private boolean isUsable(String email, String password) {
        return email != null && !email.isBlank() && password != null && password.length() >= 8;
    }
}