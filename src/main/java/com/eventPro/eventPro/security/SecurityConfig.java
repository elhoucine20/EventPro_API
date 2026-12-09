package com.eventPro.eventPro.security;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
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

    private final JwtService jwtService;

    // origines autorisees (CORS) : http://localhost:4200 en dev, le vrai domaine en prod
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{

        // configuration session en mode stateless
        // chaque requete khasha tjib m3aha les informations d'authentification f Header (Authorization: Basic <credentials>)
        http.sessionManagement(session ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));


        // desactice CSRF : API REST stateless sans authentification basée sur les cookies
        // imta nkhdmo biha : navigateur kayseft cookie automatiquement m3a request. Site khayb y9der y7awel ykhlli navigateur yseft request bla ma user y3ref. CSRF kay7mi men had l'attaque.
        http.csrf(csrf->csrf.disable());

        // gestion des erreurs
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(restAuthenticationEntryPoint)
                .accessDeniedHandler(restAccessDeniedHandler));

        // CORS
        http.cors(Customizer.withDefaults());

        // filter de JWT pass avant le filter de login
        http.addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        http.authorizeHttpRequests(auth -> auth

                // Public : inscription, connexion, Swagger =====
                .requestMatchers(HttpMethod.POST,"/api/auth/register", "/api/auth/login",
                        "/api/auth/refresh", "/api/auth/logout").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                // page d'erreur interne de Spring : sans cette regle, une erreur 500 serait transformee en 401
                .requestMatchers("/error").permitAll()
                // supervision : /health public (monitoring), tout le reste d'actuator reserve a l'ADMIN
                .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                //Utilisateur connecte
                .requestMatchers(HttpMethod.GET,"/api/auth/me").authenticated()

                // Administration
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users","/api/users/**").hasRole("ADMIN")


                // Events
                // consultation des promotions : utilisateurs authentifies
                .requestMatchers(HttpMethod.GET,"/api/events/*/promotions").authenticated()
                //consultation des events publier
                .requestMatchers(HttpMethod.GET,"/api/events", "/api/events/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/organisateurs/*/events").hasAnyRole("ORGANISATEUR", "ADMIN")

                // creation, modification, publication, annulation : ORGANISATEUR (proprietaire, verifie au service) ou ADMIN
                .requestMatchers(HttpMethod.POST, "/api/events").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/events/*").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/events/*/publier", "/api/events/*/annuler")
                .hasAnyRole("ORGANISATEUR", "ADMIN")

                // Categories de billets et promotions (creation / modification / suppression)
                .requestMatchers(HttpMethod.POST, "/api/events/*/categories", "/api/events/*/promotions")
                .hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/categories/*", "/api/promotions/*")
                .hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categories/*", "/api/promotions/*")
                .hasAnyRole("ORGANISATEUR", "ADMIN")


                // Reservations (CLIENT proprietaire ou ADMIN : la propriete est verifiee au service)
                .requestMatchers(HttpMethod.POST, "/api/events/*/reservations").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/reservations/*/annuler").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/clients/*/reservations").hasAnyRole("CLIENT", "ADMIN")


                // Billets : CLIENT proprietaire, ORGANISATEUR, AGENT, ADMIN (AVANT GET /api/reservations/**)
                .requestMatchers(HttpMethod.GET, "/api/reservations/*/billets", "/api/clients/*/billets")
                .hasAnyRole("CLIENT", "ORGANISATEUR", "AGENT_CONTROLE", "ADMIN")


                // Paiements et remboursements
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/paiement").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/reservations/*/remboursements").hasAnyRole("CLIENT", "ADMIN")

                // Consultation d'une reservation (et de son paiement / remboursements)
                .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasAnyRole("CLIENT", "ADMIN")

                // Controle d'acces : AGENT ou ADMIN
                .requestMatchers(HttpMethod.GET, "/api/billets/*/verification").hasAnyRole("AGENT_CONTROLE", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/checkin").hasAnyRole("AGENT_CONTROLE", "ADMIN")


                // Toute autre route non declaree : authentification obligatoire
                .anyRequest().authenticated()

        );
        return http.build();
    }

    // declaration une besn PasswordEncoder
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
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

    // JWT
    // Expose l'AuthenticationManager de Spring : utilise par AuthService.login
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
