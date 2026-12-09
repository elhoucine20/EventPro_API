package com.eventPro.eventPro.security;

import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.model.enums.RoleUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.model.enums.RoleUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey key; // cle de signature HS256, construite une seule fois

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        // le secret (Base64) devient une cle HMAC ; JwtProperties a deja verifie qu'il fait >= 256 bits
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    // Cree l'Access Token : sujet = id de l'utilisateur, + email et role comme "claims"
    public String generateAccessToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + properties.accessExpirationMs())) // 15 min
                .signWith(key, Jwts.SIG.HS256) // algorithme
                .compact();
    }

    // Verifie la signature + l'expiration, puis retourne l'utilisateur du token.
    // Lance JwtException si le token est invalide, modifie ou expire (le filtre l'attrape -> 401)
    public AuthenticatedUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)   // signature
                .build()
                .parseSignedClaims(token) // verifie aussi la date d'expiration
                .getPayload();

        return new AuthenticatedUser(
                UUID.fromString(claims.getSubject()),
                claims.get("email", String.class),
                RoleUser.valueOf(claims.get("role", String.class)));
    }

    // duree de vie de l'Access Token en secondes (utile pour la reponse du login)
    public long getAccessExpirationSeconds() {
        return properties.accessExpirationMs() / 1000;
    }
}
