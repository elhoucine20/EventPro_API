package com.eventPro.eventPro.service;

import com.eventPro.eventPro.dto.paiement.PaiementRequest;
import com.eventPro.eventPro.dto.paiement.PaiementResponse;
import com.eventPro.eventPro.exception.*;
import com.eventPro.eventPro.mapper.paiement.PaiementMapper;
import com.eventPro.eventPro.model.Billet;
import com.eventPro.eventPro.model.LigneReservation;
import com.eventPro.eventPro.model.Paiement;
import com.eventPro.eventPro.model.Reservation;
import com.eventPro.eventPro.model.enums.*;
import com.eventPro.eventPro.paiement.PaymentGateway;
import com.eventPro.eventPro.paiement.PaymentResult;
import com.eventPro.eventPro.repository.BilletRepository;
import com.eventPro.eventPro.repository.PaiementRepository;
import com.eventPro.eventPro.repository.ReservationRepository;
import com.eventPro.eventPro.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final BilletRepository billetRepository;
    private final PaiementMapper paiementMapper;
    private final PaymentGateway paymentGateway;


    @Transactional
    public PaiementResponse payer(UUID reservationId, PaiementRequest request, AuthenticatedUser currentUser){
        LocalDateTime now = LocalDateTime.now();
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + reservationId));

        checkAccess(reservation, currentUser);   // proprietaire ou ADMIN, AVANT l'idempotence

        // NOUVEAU : idempotence
        Optional<Paiement> deja = paiementRepository.findByIdempotencyKey(request.idempotencyKey());
        if (deja.isPresent()) {
            return replay(deja.get(), reservationId, request.montant());
        }

        checkAccess(reservation, currentUser);
        checkPayable(reservation, now);
        checkMontant(reservation, request.montant());                 // NOUVEAU

        Paiement paiement = paiementRepository.findByReservationId(reservationId)
                .orElseGet(() -> Paiement.builder().reservation(reservation).build()); // orElseGet ??
        paiement.setReference(generateReference());
        paiement.setMontant(reservation.getMontantTotal());
        paiement.setDatePaiement(now);
        paiement.setIdempotencyKey(request.idempotencyKey());         // NOUVEAU

        boolean simulerEchec = Boolean.TRUE.equals(request.simulerEchec());
        PaymentResult result = paymentGateway.charge(paiement.getMontant(), paiement.getReference(), simulerEchec);

        if (result.success()) {
            paiement.setStatut(StatutPaiement.SUCCESS);
            reservation.setStatut(StatutReservation.CONFIRMED);
            genererBillets(reservation, now);
        } else {
            paiement.setStatut(StatutPaiement.FAILED);
        }

        return paiementMapper.toResponse(paiementRepository.save(paiement));
    }

    //
    @Transactional(readOnly = true)
    public PaiementResponse getByReservation(UUID reservationId, AuthenticatedUser currentUser) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable : " + reservationId));
        checkAccess(reservation, currentUser);
        Paiement paiement = paiementRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun paiement pour cette reservation"));
        return paiementMapper.toResponse(paiement);
    }



    // heapers
    private void checkAccess(Reservation reservation, AuthenticatedUser currentUser) {
        if (currentUser.isAdmin()) {
            return;
        }
        if (!reservation.getClient().getId().equals(currentUser.id())) {
            throw new ForbiddenOperationException("Cette reservation ne vous appartient pas");
        }
    }

    private void checkPayable(Reservation reservation, LocalDateTime now) {

        if (reservation.getStatut() == StatutReservation.EXPIRED) {
            throw new ReservationExpiredException("La réservation a expiré");
        }

        if (reservation.getStatut() != StatutReservation.PENDING_PAYMENT) {
            throw new BusinessRuleException(
                    "Cette reservation ne peut pas etre payee (statut : " + reservation.getStatut() + ")");

        }

        if (reservation.getEvent().getStatut() == StatusEvenment.CANCELLED) {
            throw new BusinessRuleException("L'evenement a ete annule : le paiement n'est plus possible");
        }

        if (reservation.getDateExpiration().isBefore(now)) {
            throw new ReservationExpiredException("La reservation a expire");
        }
    }

    private String generateReference() {
        String reference;
        do {
            reference = "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (paiementRepository.existsByReference((reference)));
        return reference;
    }

    private void genererBillets(Reservation reservation, LocalDateTime now) {
        List<Billet> billets = new ArrayList<>();
        for (LigneReservation ligne : reservation.getLignes()) {
            for (int i = 0; i < ligne.getQuantite(); i++) {
                billets.add(Billet.builder()
                        .code(generateBilletCode())
                        .dateEmission(now)
                        .statut(StatutBillet.VALID)
                        .ligneReservation(ligne)
                        .categorieBillet(ligne.getCategorieBillet())
                        .build());
            }
        }
        billetRepository.saveAll(billets);
    }

    private String generateBilletCode() {
        return "BIL-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }



    private PaiementResponse replay(Paiement existant, UUID reservationId, BigDecimal montant) {
        boolean memePanier = existant.getReservation().getId().equals(reservationId)
                && existant.getMontant().compareTo(montant) == 0;
        if (!memePanier) {
            throw new IdempotencyConflictException(
                    "Cette cle d'idempotence a deja ete utilisee avec une autre reservation ou un autre montant");
        }
        return paiementMapper.toResponse(existant);
    }

    private void checkMontant(Reservation reservation, BigDecimal montant) {
        if (reservation.getMontantTotal().compareTo(montant) != 0) {
            throw new BusinessRuleException("Le montant ne correspond pas au total de la réservation (attendu : "
                    + reservation.getMontantTotal() + ")");
        }
    }
}
