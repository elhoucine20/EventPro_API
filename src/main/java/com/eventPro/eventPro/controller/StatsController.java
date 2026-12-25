package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.stats.EventStatsResponse;
import com.eventPro.eventPro.dto.stats.OrganisateurStatsResponse;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;
import com.eventPro.eventPro.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/organisateurs/{organisateurId}/stats")
    public OrganisateurStatsResponse statsOrganisateur(@PathVariable UUID organisateurId,
                                                       @CurrentUser AuthenticatedUser currentUser) {
        return statsService.statsOrganisateur(organisateurId, currentUser);
    }

    @GetMapping("/events/{eventId}/stats")
    public EventStatsResponse statsEvent(@PathVariable UUID eventId,
                                         @CurrentUser AuthenticatedUser currentUser) {
        return statsService.statsEvent(eventId, currentUser);
    }
}