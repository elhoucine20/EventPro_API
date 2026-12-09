package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.auth.AuthResponse;
import com.eventPro.eventPro.dto.auth.LoginRequest;
import com.eventPro.eventPro.dto.auth.RefreshRequest;
import com.eventPro.eventPro.dto.auth.RegisterRequest;
import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).toList());
    }

    // JWT

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
    }

}

        /*
- Authentication authentication : Spring injecte l'utilisateur actuellement authentifié.
- authentication.getName() : récupère son username.
- authentication.getAuthorities() : récupère ses rôles.
         */
