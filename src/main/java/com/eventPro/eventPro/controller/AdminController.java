package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.dto.remboursement.RemboursementResponse;
import com.eventPro.eventPro.dto.reservation.ReservationResponse;
import com.eventPro.eventPro.model.enums.RoleUser;
import com.eventPro.eventPro.model.enums.StatutRemboursement;
import com.eventPro.eventPro.model.enums.StatutReservation;
import com.eventPro.eventPro.security.AuthenticatedUser;
import com.eventPro.eventPro.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


//
import org.springframework.security.core.Authentication;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // TEMPORAIRE : adminId sera remplacé par l'utilisateur connecté
    @GetMapping("/users")
    public PagedModel<UserResponse> listUsers(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) RoleUser role,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return new PagedModel<>(adminService.listUsers(currentUser.id(), role, pageable));
    }

    @GetMapping("/reservations")
    public PagedModel<ReservationResponse> listReservations(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(required = false) StatutReservation statut,
            @RequestParam(required = false) UUID eventId,
            @RequestParam(required = false) UUID clientId,
            @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(adminService.listReservations(currentUser.id(), statut, eventId, clientId, pageable));
    }

    @GetMapping("/remboursements")
    public PagedModel<RemboursementResponse> listRemboursements(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @RequestParam(defaultValue = "REJECTED") StatutRemboursement statut,
            @PageableDefault(size = 20, sort = "dateDemande", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(adminService.listRemboursements(currentUser.id(), statut, pageable));
    }

    @PatchMapping("/remboursements/{id}/approuver")
    public RemboursementResponse approuverRemboursement(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return adminService.approuverRemboursement(currentUser.id(), id);
    }

}