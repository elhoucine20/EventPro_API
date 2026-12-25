package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.promotion.PromotionRequest;
import com.eventPro.eventPro.dto.promotion.PromotionResponse;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;
import com.eventPro.eventPro.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping("/events/{eventId}/promotions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "create promotion")
    public PromotionResponse create(@PathVariable UUID eventId,
                                    @Valid @RequestBody PromotionRequest request,
                                    @CurrentUser AuthenticatedUser currentUser) {
        return promotionService.create(eventId, request, currentUser);
    }

    @Operation(summary = "lister les promotions")
    @GetMapping("/events/{eventId}/promotions")
    public List<PromotionResponse> listByEvent(@PathVariable UUID eventId,
                                               @CurrentUser AuthenticatedUser currentUser) {
        return promotionService.listByEvent(eventId, currentUser);
    }

    @PutMapping("/promotions/{id}")
    @Operation(summary = "modifier une promotion")
    public PromotionResponse update(@PathVariable UUID id,
                                    @Valid @RequestBody PromotionRequest request,
                                    @CurrentUser AuthenticatedUser currentUser) {
        return promotionService.update(id, request, currentUser);
    }

    @DeleteMapping("/promotions/{id}")
    @Operation(summary = "supprimer une promotion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @CurrentUser AuthenticatedUser currentUser) {
        promotionService.delete(id, currentUser);
    }}