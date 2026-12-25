package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.ticket.TicketResponse;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;
import com.eventPro.eventPro.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/reservations/{id}/billets")
    public List<TicketResponse> listByReservation(@PathVariable UUID id,
                                                  @CurrentUser AuthenticatedUser currentUser) {
        return ticketService.listByReservation(id, currentUser);
    }

    @GetMapping("/clients/{clientId}/billets")
    public PagedModel<TicketResponse> listByClient(
            @PathVariable UUID clientId,
            @PageableDefault(size = 10, sort = "dateEmission", direction = Sort.Direction.DESC) Pageable pageable,
            @CurrentUser AuthenticatedUser currentUser) {
        return new PagedModel<>(ticketService.listByClient(clientId, pageable, currentUser));
    }}