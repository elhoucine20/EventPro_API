package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.ticket.CheckInRequest;
import com.eventPro.eventPro.dto.ticket.VerificationResponse;
import com.eventPro.eventPro.service.CheckInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.security.CurrentUser;   // controllers ghir


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @GetMapping("/billets/{code}/verification")
    public VerificationResponse verifier(@PathVariable String code, @CurrentUser AuthenticatedUser currentUser) {
        return checkInService.verifier(code, currentUser);
    }

    @PostMapping("/checkin")
    public VerificationResponse composter(@Valid @RequestBody CheckInRequest request,
                                          @CurrentUser AuthenticatedUser currentUser) {
        return checkInService.composter(request, currentUser);
    }
}