package com.eventPro.eventPro.service;


import com.eventPro.eventPro.dto.auth.AuthResponse;
import com.eventPro.eventPro.dto.auth.LoginRequest;
import com.eventPro.eventPro.dto.auth.RefreshRequest;
import com.eventPro.eventPro.dto.auth.RegisterRequest;
import com.eventPro.eventPro.dto.user.RegisterClientRequest;
import com.eventPro.eventPro.dto.user.RegisterOrganisateurRequest;
import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.exception.BusinessRuleException;
import com.eventPro.eventPro.exception.ForbiddenOperationException;
import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.model.enums.RoleUser;
import com.eventPro.eventPro.repository.UserRepository;
import com.eventPro.eventPro.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;


    // Inscription publique : uniquement CLIENT ou ORGANISATEUR (brief 3.2)
    public UserResponse register(RegisterRequest request){

        // client
        if (request.role() == RoleUser.CLIENT){
            if (isBlank(request.phone())) {
                throw new BusinessRuleException("Le telephone est obligatoire pour un client");
            }
            return userService.registerClient(new RegisterClientRequest(
                    request.name(), request.email(), request.password(), request.phone()));
        }

        // organistaeur
        if (request.role() == RoleUser.ORGANISATEUR) {
            if (isBlank(request.nomOrganisation())) {
                throw new BusinessRuleException("Le nom de l'organisation est obligatoire pour un organisateur");
            }
            return userService.registerOrganisateur(new RegisterOrganisateurRequest(
                    request.name(), request.email(), request.password(), request.nomOrganisation()));
        }
        // ADMIN et AGENT_CONTROLE ne peuvent pas etre attribues par l'inscription publique
        throw new ForbiddenOperationException("Ce role ne peut pas etre attribue lors de l'inscription");

    }

    // Connexion : Spring verifie email + mot de passe (BCrypt). Mauvais identifiants => AuthenticationException => 401
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email).orElseThrow(); // existe : l'authentification a reussi
        return buildResponse(user, refreshTokenService.create(user));
    }

    // Renouvellement : l'ancien refresh token est revoque, un nouveau couple de tokens est genere
    @Transactional
    public AuthResponse refresh(String refreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(refreshToken);
        return buildResponse(rotation.user(), rotation.refreshToken());
    }

    // Deconnexion : revoque le refresh token utilise
    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }

    // ---------- helpers ----------
    private AuthResponse buildResponse(User user, String refreshToken) {
        return new AuthResponse(jwtService.generateAccessToken(user), refreshToken,
                "Bearer", jwtService.getAccessExpirationSeconds());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

}
