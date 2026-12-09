package com.eventPro.eventPro.service;

import com.eventPro.eventPro.exception.InvalidTokenException;
import com.eventPro.eventPro.model.RefreshToken;
import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.repository.RefreshTokenRepository;
import com.eventPro.eventPro.security.JwtProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    private final SecureRandom secureRandom = new SecureRandom();

    // Resultat d'une rotation : l'utilisateur (pour generer l'Access Token) + le nouveau refresh token en clair
    public record Rotation(User user, String refreshToken) {}

    // Cree un refresh token pour l'utilisateur. Retourne le token EN CLAIR (envoye au client une seule fois) ;
    // seul son hash est sauvegarde en base.
    @Transactional
    public String create(User user) {
        // 32 octets aleatoires (256 bits) generes par un generateur cryptographique
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant now = Instant.now();
        refreshTokenRepository.save(RefreshToken.builder()
                .tokenHash(hash(rawToken))
                .user(user)
                .createdAt(now)
                .expiresAt(now.plusMillis(jwtProperties.refreshExpirationMs())) // 7 jours
                .revoked(false)
                .build());
        return rawToken;
    }

    // Renouvellement : verifie l'ancien token, le revoque, et en genere un nouveau (brief 3.2).
    @Transactional
    public Rotation rotate(String rawToken) {
        RefreshToken old = findValid(rawToken);
        old.setRevoked(true); // l'ancien token ne marchera plus jamais
        String newRaw = create(old.getUser());
        return new Rotation(old.getUser(), newRaw);
    }

    // Deconnexion : revoque le token utilise.
    @Transactional
    public void revoke(String rawToken) {
        findValid(rawToken).setRevoked(true);
    }

    // ---------- helpers ----------
    // retrouve le token par son hash ; refuse s'il est inconnu, revoque ou expire
    private RefreshToken findValid(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidTokenException("Refresh token invalide");
        }
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token invalide"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidTokenException("Refresh token invalide"); // meme message : on ne donne pas de detail
        }
        return token;
    }

    // SHA-256 en hexadecimal (64 caracteres)
    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
