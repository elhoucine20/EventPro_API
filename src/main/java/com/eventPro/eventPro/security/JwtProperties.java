package com.eventPro.eventPro.security;

import io.jsonwebtoken.io.Decoders;
import org.springframework.boot.context.properties.ConfigurationProperties;

// Lit le bloc "jwt:" du yml (secret + durees de validite)
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long accessExpirationMs, long refreshExpirationMs) {

    // Verifie au demarrage : sinon l'application refuse de demarrer (fail fast)
    public JwtProperties {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET est obligatoire");
        }
        // le secret est en Base64 : on le decode et on verifie qu'il fait au moins 32 octets (256 bits)
        if (Decoders.BASE64.decode(secret).length < 32) {
            throw new IllegalStateException("JWT_SECRET doit contenir au moins 256 bits (32 octets)");
        }
        if (accessExpirationMs <= 0 || refreshExpirationMs <= 0) {
            throw new IllegalStateException("Les durees JWT doivent etre positives");
        }
    }
}
