package com.eventPro.eventPro.security;

import com.fasterxml.jackson.databind.ObjectMapper;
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

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{

        // Active Http Basic
        // serveur kaygol l client belli had l'application katsta3mel HTTP Basic, w smit had l'espace d'authentification hiya EventPro.
        // realm : Le realm est un nom que le serveur utilise pour identifier une zone ou un contexte d'authentification.
        //http.authorizeHttpRequests(auth->auth.anyRequest().authenticated()) // doit authentifie pour any request
          //      .httpBasic(basic->basic.realmName("EventPro"));


       // http.authorizeHttpRequests(auth -> auth
         //     .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
           //     .anyRequest().authenticated()
        //).httpBasic(basic->basic.realmName("EventPro"));



        // configuration session en mode stateless
        // On choisit STATELESS : chaque requete khasha tjib m3aha les informations d'authentification f Header (Authorization: Basic <credentials>)
        http.sessionManagement(session
                                                   ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));


        // desactice CSRF : API REST stateless sans authentification basée sur les cookies
        // imta nkhdmo biha : navigateur kayseft cookie automatiquement m3a request. Site khayb y9der y7awel ykhlli navigateur yseft request bla ma user y3ref. CSRF kay7mi men had l'attaque.
        http.csrf(csrf->csrf.disable());

        // activation cord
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


                // Autres routes
                .anyRequest().authenticated()

        ).httpBasic(basic -> basic.realmName("EventPro"));


        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
        );

        return http.build();
    }

    // declaration une besn PasswordEncoder
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }



    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles("ADMIN")
                .build();

        UserDetails organisateur = User.withUsername("organisateur")
                .password(passwordEncoder.encode("Orga@123"))
                .roles("ORGANISATEUR")
                .build();

        UserDetails client = User.withUsername("client")
                .password(passwordEncoder.encode("Client@123"))
                .roles("CLIENT")
                .build();

        UserDetails agent = User.withUsername("agent")
                .password(passwordEncoder.encode("Agent@123"))
                .roles("AGENT_CONTROLE")
                .build();

        return new InMemoryUserDetailsManager(
                admin, organisateur, agent, client
        );
    }

    // InMemoryUserDetailsManager permet de créer et de gérer des utilisateurs directement en mémoire, sans utiliser une base de données.


}
