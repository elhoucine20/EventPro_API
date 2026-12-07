package com.eventPro.eventPro.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// 401 : pas authentifie (pas de credentials, mauvais mot de passe, utilisateur inconnu)
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        // header obligatoire en HTTP Basic : dit au client quel schema utiliser
        response.setHeader("WWW-Authenticate", "Basic realm=\"EventPro\"");
        // message generique : ne revele pas si l'utilisateur existe
        SecurityErrorWriter.write(request, response, 401, "Unauthorized",
                "Authentification requise ou identifiants invalides");
    }
}