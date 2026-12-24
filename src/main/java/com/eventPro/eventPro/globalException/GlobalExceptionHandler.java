package com.eventPro.eventPro.globalException;

import com.eventPro.eventPro.exception.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

@RestControllerAdvice // utilisant quand exception dans une controller
public class GlobalExceptionHandler {

    // email used
    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ResponseEntity<ErrorResponse> handelEmailUsed(EmailAlreadyUsedException exception){
        return build(HttpStatus.CONFLICT,exception.getMessage(),null);
    }

    // not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handelNotFound(ResourceNotFoundException exception){
        return build(HttpStatus.NOT_FOUND,exception.getMessage(),null);
    }


    // coté validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception){
        Map<String,String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST,"les donnees invalide",errors);
    }


    // log
    //private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // quand 2 inscriptions simultanees avec la meme email
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException exception){
       // log.error("Erreur d'intégrité de la base de données", exception);

        return build(HttpStatus.CONFLICT,"conflit avec les donnees existantes",null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(status.value())
                        .message(message)
                        .errors(errors)
                        .build());
    }


    // commence a event
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException exception){
        return build(HttpStatus.BAD_REQUEST,exception.getMessage(),null);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErrorResponse> handleForBidden(ForbiddenOperationException exception){
        return build(HttpStatus.FORBIDDEN,exception.getMessage(),null);
    }

    // reservation expired
    @ExceptionHandler(ReservationExpiredException.class)
    public ResponseEntity<ErrorResponse> handleReservationExpired(ReservationExpiredException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<ErrorResponse> handleIdempotencyConflict(IdempotencyConflictException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }



    // for agent tivket
    @ExceptionHandler(TicketAlreadyUsedException.class)
    public ResponseEntity<ErrorResponse> handleTicketAlreadyUsed(TicketAlreadyUsedException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(TicketInvalidException.class)
    public ResponseEntity<ErrorResponse> handleTicketInvalid(TicketInvalidException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), null);
    }


    // Securite : token sans role metier exploitable -> 403 (sinon le catch-all le transformerait en 500)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "Acces refuse : droits insuffisants pour cette ressource", null);
    }

    // Securite : pas d'authentification dans le contexte -> 401
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Authentification requise", null);
    }
}
