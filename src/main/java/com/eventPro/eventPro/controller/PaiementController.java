package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.paiement.PaiementRequest;
import com.eventPro.eventPro.dto.paiement.PaiementResponse;
import com.eventPro.eventPro.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;   // controllers ghir

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaiementController {

    private final PaiementService paiementService;

    @PostMapping("/reservations/{id}/paiement")
    public PaiementResponse payer(@PathVariable UUID id,
                                  @Valid @RequestBody PaiementRequest request,
                                  @CurrentUser AuthenticatedUser currentUser) {
        return paiementService.payer(id, request, currentUser);
    }

    @GetMapping("/reservations/{id}/paiement")
    public PaiementResponse getByReservation(@PathVariable UUID id,
                                             @CurrentUser AuthenticatedUser currentUser) {
        return paiementService.getByReservation(id, currentUser);
    }
}
