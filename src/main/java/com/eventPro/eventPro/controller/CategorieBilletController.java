package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.categorie.CategorieBilletRequest;
import com.eventPro.eventPro.dto.categorie.CategorieBilletResponse;
import com.eventPro.eventPro.service.CategorieBilletSercice;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;   // controllers ghir


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategorieBilletController {

    private final CategorieBilletSercice categorieBilletSercice;

    @PostMapping("/events/{eventId}/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create Categorie Bellit")
    public CategorieBilletResponse create(@PathVariable UUID eventId, @Valid @RequestBody CategorieBilletRequest request,
                                          @CurrentUser AuthenticatedUser currentUser){
        return categorieBilletSercice.create(eventId, request, currentUser);
    }

    @GetMapping("/events/{eventId}/categories")
    @Operation(summary = "Lister by event id")
    public List<CategorieBilletResponse> listByEvent(@PathVariable UUID eventId){
        return categorieBilletSercice.listByEvent(eventId);
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update Categorie Bellit")
    public CategorieBilletResponse update(@PathVariable UUID id, @Valid @RequestBody CategorieBilletRequest request,
                                          @CurrentUser AuthenticatedUser currentUser){
        return categorieBilletSercice.update(id, request, currentUser);
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Delete Categorie Bellit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @CurrentUser AuthenticatedUser currentUser){
        categorieBilletSercice.delete(id, currentUser);
    }
}
