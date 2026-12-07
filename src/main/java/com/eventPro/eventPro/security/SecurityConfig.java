package com.eventPro.eventPro.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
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

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{

        // configuration session en mode stateless
        // On choisit STATELESS : chaque requete khasha tjib m3aha les informations d'authentification f Header (Authorization: Basic <credentials>)
        http.sessionManagement(session
                                                   ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));


        // desactice CSRF : API REST stateless sans authentification basée sur les cookies
        // imta nkhdmo biha : navigateur kayseft cookie automatiquement m3a request. Site khayb y9der y7awel ykhlli navigateur yseft request bla ma user y3ref. CSRF kay7mi men had l'attaque.
        http.csrf(csrf->csrf.disable());

        // gestion des erreurs
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler));

        // CORS
        http.cors(Customizer.withDefaults());

        http.authorizeHttpRequests(auth -> auth

                // eventes
                // Consultation publique des événements
                .requestMatchers(HttpMethod.GET, "/api/events/**")
                .permitAll()

                // Création d'événements
                .requestMatchers(HttpMethod.POST, "/api/events")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // Publication d'événements
                .requestMatchers(HttpMethod.PUT, "/api/events/*/publier")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // Administration
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // reservation
                        // Création de réservation
                        .requestMatchers(HttpMethod.POST, "/api/events/*/reservations")
                        .hasRole("CLIENT")

                        // Consultation des réservations
                        .requestMatchers(HttpMethod.GET, "/api/reservations/**")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/clients/*/reservations")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Annulation de réservation
                        .requestMatchers(HttpMethod.PATCH, "/api/reservations/*/annuler")
                        .hasRole("CLIENT")

                // paiments
                        // Paiement d'une réservation
                        .requestMatchers(HttpMethod.POST, "/api/reservations/*/paiement")
                        .hasRole("CLIENT")

                        // Consultation du paiement
                        .requestMatchers(HttpMethod.GET, "/api/reservations/*/paiement")
                        .hasAnyRole("CLIENT", "ADMIN")

                // roumborcements
                        // Demande de remboursement
                        .requestMatchers(HttpMethod.POST, "/api/reservations/*/remboursements")
                        .hasAnyRole("CLIENT", "ADMIN")

                        // Consultation des remboursements
                        .requestMatchers(HttpMethod.GET, "/api/reservations/*/remboursements")
                        .hasAnyRole("CLIENT", "ADMIN")

                //checkin billets
                        // Vérification d'un billet
                        .requestMatchers(HttpMethod.GET, "/api/billets/*/verification")
                        .hasAnyRole("AGENT_CONTROLE", "ADMIN")

                        // Validation / compostage d'un billet
                        .requestMatchers(HttpMethod.POST, "/api/checkin")
                        .hasAnyRole("AGENT_CONTROLE", "ADMIN")

                // Endpoints complémentaires
                .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()

                // swagger
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                // Autres routes
                .anyRequest().authenticated()

        ).httpBasic(basic -> basic
                .realmName("EventPro")
                .authenticationEntryPoint(restAuthenticationEntryPoint));

        return http.build();
    }

    // declaration une besn PasswordEncoder
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

   /* @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder,
                                                 SecurityUsersProperties props) {
        List<UserDetails> users = props.users().stream()
                .map(u -> (UserDetails) User.withUsername(u.username())
                        .password(passwordEncoder.encode(u.password()))
                        .roles(u.role())
                        .build())
                .toList();
        return new InMemoryUserDetailsManager(users);
    }*/
   @Bean
   public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
       UserDetails admin = User.withUsername("admin")
               .password(passwordEncoder.encode("Admin@123")).roles("ADMIN").build();
       UserDetails organisateur = User.withUsername("organisateur")
               .password(passwordEncoder.encode("Orga@123")).roles("ORGANISATEUR").build();
       UserDetails client = User.withUsername("client")
               .password(passwordEncoder.encode("Client@123")).roles("CLIENT").build();
       UserDetails agent = User.withUsername("agent")
               .password(passwordEncoder.encode("Agent@123")).roles("AGENT_CONTROLE").build();
       return new InMemoryUserDetailsManager(admin, organisateur, agent, client);
   }
    // InMemoryUserDetailsManager permet de créer et de gérer des utilisateurs directement en mémoire, sans utiliser une base de données.

    // CORS
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

}
