package com.eventPro.eventPro.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX) && SecurityContextHolder.getContext().getAuthentication() == null){
            String token = header.substring(BEARER_PREFIX.length());

            try {
                    AuthenticatedUser user = jwtService.parse(token); //verifie la signature et l'expiration

                // "connecte" l'utilisateur : principal = lui, authorities = ROLE_role
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        user,null, List.of(new SimpleGrantedAuthority("ROLE_"+user.role().name()))
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }catch (JwtException | IllegalArgumentException e){
                // token invalid / expire / modifier / n'est connecte
                // une route protege rependra 401
                SecurityContextHolder.clearContext();
            }
        }
        // dans tout les cas la requete continue sans chemin
        filterChain.doFilter(request,response);
    }
}
