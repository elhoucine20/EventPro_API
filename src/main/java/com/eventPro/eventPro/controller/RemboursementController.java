package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.remboursement.RemboursementRequest;
import com.eventPro.eventPro.dto.remboursement.RemboursementResponse;
import com.eventPro.eventPro.service.RemboursementService;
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
public class RemboursementController {

    private final RemboursementService remboursementService;

    @PostMapping("/reservations/{id}/remboursements")
    @ResponseStatus(HttpStatus.CREATED)
    public RemboursementResponse demander(@PathVariable UUID id,
                                          @Valid @RequestBody RemboursementRequest request,
                                          @CurrentUser AuthenticatedUser currentUser) {
        return remboursementService.demander(id, request, currentUser);
    }

    @GetMapping("/reservations/{id}/remboursements")
    public List<RemboursementResponse> getByReservation(@PathVariable UUID id,
                                                        @CurrentUser AuthenticatedUser currentUser) {
        return remboursementService.getByReservation(id, currentUser);
    }
}