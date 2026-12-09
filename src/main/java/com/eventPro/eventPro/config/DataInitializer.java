package com.eventPro.eventPro.config;

import com.eventPro.eventPro.model.AgentControle;
import com.eventPro.eventPro.model.Administrateur;
import com.eventPro.eventPro.model.enums.RoleUser;
import com.eventPro.eventPro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Cree un admin et un agent de test AU DEMARRAGE, uniquement en profil "dev" (jamais en prod)
@Component
@Profile("dev") //
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@eventpro.com")) { // idempotent : pas de doublon au redemarrage
            userRepository.save(Administrateur.builder()
                    .name("Admin")
                    .email("admin@eventpro.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(RoleUser.ADMIN)
                    .build());
        }
        if (!userRepository.existsByEmail("agent@eventpro.com")) {
            userRepository.save(AgentControle.builder()
                    .name("Agent")
                    .email("agent@eventpro.com")
                    .password(passwordEncoder.encode("Agent@123"))
                    .role(RoleUser.AGENT_CONTROLE)
                    .build());
        }
    }
}