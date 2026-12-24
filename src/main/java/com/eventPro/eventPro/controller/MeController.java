package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MeController {

    // l'utilisateur connecte (la ligne locale est creee si c'est sa premiere requete)
    @GetMapping("/me")
    public AuthenticatedUser me(@CurrentUser AuthenticatedUser currentUser) {
        return currentUser;
    }
}