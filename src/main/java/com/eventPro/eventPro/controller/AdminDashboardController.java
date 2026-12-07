package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.repository.BilletRepository;
import com.eventPro.eventPro.repository.EventRepository;
import com.eventPro.eventPro.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final EventRepository eventRepository;               // adapte le nom
    private final ReservationRepository reservationRepository;   // adapte le nom
    private final BilletRepository billetRepository;             // adapte le nom

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        return Map.of(
                "evenements", eventRepository.count(),
                "reservations", reservationRepository.count(),
                "billets", billetRepository.count());
    }
}