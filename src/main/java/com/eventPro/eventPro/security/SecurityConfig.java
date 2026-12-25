package com.eventPro.eventPro.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;
    private final KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter;

    // origines autorisees (CORS)
    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // stateless : aucune session HTTP, chaque requete porte son JWT (Authorization: Bearer ...)
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // CSRF desactive : API stateless, Bearer token uniquement (pas de cookie d'authentification)
        http.csrf(csrf -> csrf.disable());

        // CORS
        http.cors(Customizer.withDefaults());

        // erreurs JSON : 401 (pas authentifie) et 403 (role insuffisant)
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler));

        // Resource Server : valide le JWT Keycloak (signature, iss, exp, aud) puis convertit les roles
        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtAuthenticationConverter))
                // token invalide / expire / altere : meme reponse JSON 401
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler));

        http.authorizeHttpRequests(auth -> auth

                // ===== Public =====
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                // sans cette regle, une erreur 500 serait transformee en 401
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                // ===== Administration =====
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")

                // ===== Events =====
                // promotions d'un event : utilisateurs authentifies (AVANT les GET publics)
                .requestMatchers(HttpMethod.GET, "/api/events/*/promotions").hasAnyRole("ORGANISATEUR", "ADMIN")
                // catalogue public : liste, detail, categories de billets
                .requestMatchers(HttpMethod.GET, "/api/events", "/api/events/*", "/api/events/*/categories").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/organisateurs/*/events").hasAnyRole("ORGANISATEUR", "ADMIN")

                // creation, modification, publication, annulation : ORGANISATEUR (proprietaire verifie au service) ou ADMIN
                .requestMatchers(HttpMethod.POST, "/api/events").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/events/*").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/events/*/publier", "/api/events/*/annuler")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // categories de billets et promotions (creation / modification / suppression)
                .requestMatchers(HttpMethod.POST, "/api/events/*/categories", "/api/events/*/promotions")
                .hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/categories/*", "/api/promotions/*")
                .hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categories/*", "/api/promotions/*")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // statistiques : ORGANISATEUR (proprietaire verifie au service) ou ADMIN
                .requestMatchers(HttpMethod.GET, "/api/organisateurs/*/stats", "/api/events/*/stats")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // ===== Reservations (CLIENT proprietaire ou ADMIN : la propriete est verifiee au service) =====
                .requestMatchers(HttpMethod.POST, "/api/events/*/reservations").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/reservations/*/annuler").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/clients/*/reservations").hasAnyRole("CLIENT", "ADMIN")

                // ===== Billets (AVANT GET /api/reservations/**) =====
                .requestMatchers(HttpMethod.GET, "/api/reservations/*/billets", "/api/clients/*/billets")
                .hasAnyRole("CLIENT", "ORGANISATEUR", "ADMIN")

                // ===== Paiements et remboursements =====
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/paiement").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/remboursements").hasAnyRole("CLIENT", "ADMIN")

                // consultation d'une reservation (et de son paiement / remboursements)
                .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasAnyRole("CLIENT", "ADMIN")

                // ===== Controle d'acces : AGENT_CONTROLE ou ADMIN =====
                .requestMatchers(HttpMethod.GET, "/api/billets/*/verification").hasAnyRole("AGENT_CONTROLE", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/checkin").hasAnyRole("AGENT_CONTROLE", "ADMIN")

                // toute autre route non declaree : authentification obligatoire
                .anyRequest().authenticated()
        );
        return http.build();
    }

    // CORS
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}