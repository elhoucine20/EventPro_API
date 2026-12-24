package com.eventPro.eventPro.security;

import io.swagger.v3.oas.annotations.Parameter;

import java.lang.annotation.*;

// Injecte l'utilisateur connecte (AuthenticatedUser) dans un parametre de controller
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Parameter(hidden = true)   // ne pas l'afficher comme parametre dans Swagger
public @interface CurrentUser {
}