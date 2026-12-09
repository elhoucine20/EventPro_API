package com.eventPro.eventPro.repository;

import com.eventPro.eventPro.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    // on retrouve un token a partir du hash de ce que le client envoie
    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
