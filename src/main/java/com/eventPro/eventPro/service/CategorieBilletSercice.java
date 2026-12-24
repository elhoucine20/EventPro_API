package com.eventPro.eventPro.service;

import com.eventPro.eventPro.dto.categorie.CategorieBilletRequest;
import com.eventPro.eventPro.dto.categorie.CategorieBilletResponse;
import com.eventPro.eventPro.exception.BusinessRuleException;
import com.eventPro.eventPro.exception.ForbiddenOperationException;
import com.eventPro.eventPro.exception.ResourceNotFoundException;
import com.eventPro.eventPro.mapper.categorie.CategorieBilletMapper;
import com.eventPro.eventPro.model.CategorieBillet;
import com.eventPro.eventPro.model.Event;
import com.eventPro.eventPro.model.enums.StatusEvenment;
import com.eventPro.eventPro.repository.CategorieBilletRepository;
import com.eventPro.eventPro.repository.EventRepository;
import com.eventPro.eventPro.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategorieBilletSercice {

    private final EventRepository eventRepository;
    private final CategorieBilletMapper categorieBilletMapper;
    private final CategorieBilletRepository categorieBilletRepository;
    private final DisponibiliteService disponibiliteService;

    @Transactional
    public CategorieBilletResponse create(UUID eventId, CategorieBilletRequest request, AuthenticatedUser currentUser){

        Event event = findEvent(eventId);
        checkOwner(event, currentUser);
        checkEventActive(event);
        validate(request);
        checkNomUnique(eventId,request.nom());

        CategorieBillet categorie = categorieBilletMapper.toEntity(request);
        categorie.setEvent(event);
        CategorieBillet saved = categorieBilletRepository.save(categorie);
        return categorieBilletMapper.toResponse(saved, Math.toIntExact(saved.getQuantiteTotale()));
    }

    @Transactional(readOnly = true)
    public List<CategorieBilletResponse> listByEvent(UUID eventId){
        Event event = findEvent(eventId);
        if (event.getStatut() != StatusEvenment.PUBLISHED){
            throw new ResourceNotFoundException("evenment introuvable : "+ eventId);
        }
        List<CategorieBillet> categories = categorieBilletRepository.findByEventId(eventId);
        Map<UUID, Integer> places = disponibiliteService.placesParCategorie(eventId, categories);
        return categories.stream()
                .map(c -> categorieBilletMapper.toResponse(c, places.get(c.getId())))
                .toList();    }

    @Transactional
    public CategorieBilletResponse update(UUID id,CategorieBilletRequest request,AuthenticatedUser currentUser){
        CategorieBillet categorie = findCategorie(id);
        Event event = categorie.getEvent();
        checkOwner(event, currentUser);
        checkEventActive(event);
        validate(request);
        if (!categorie.getNom().equalsIgnoreCase(request.nom())){
            checkNomUnique(event.getId(),request.nom());
        }
        categorieBilletMapper.updateEntity(request,categorie);
        Map<UUID, Integer> places = disponibiliteService.placesParCategorie(event.getId(), List.of(categorie));
        return categorieBilletMapper.toResponse(categorie, places.get(categorie.getId()));    }

    @Transactional
    public void delete(UUID id , AuthenticatedUser currentUser){
        CategorieBillet categorie = findCategorie(id);
        Event event = categorie.getEvent();
        checkOwner(event, currentUser);
        checkEventActive(event);

        if (event.getStatut() == StatusEvenment.PUBLISHED && categorieBilletRepository.countByEventId(event.getId()) <= 1){
            throw new BusinessRuleException("impossible de delete la dernier categorie d'un event publier");
        }
        categorieBilletRepository.delete(categorie);
    }

    // ---------- helpers ----------

    private Event findEvent(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("evenement introuvable : " + id));
    }

    private CategorieBillet findCategorie(UUID id) {
        return categorieBilletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie introuvable : " + id));
    }

    private void checkOwner(Event event, AuthenticatedUser currentUser){
        if (currentUser.isAdmin()) {
            return;
        }
        if (!event.getOrganisateur().getId().equals(currentUser.id())){
            throw new ForbiddenOperationException("vous n'este pas l'organiateur de cette event !!");
        }
    }

    private void checkEventActive(Event event){
        if (event.getStatut() == StatusEvenment.CANCELLED || event.getStatut() == StatusEvenment.COMPLETED){
            throw new BusinessRuleException("impossible de gerer les categories d'un event annuller ou terminer !!");
        }
    }

    private void validate(CategorieBilletRequest request){
        if (request.quotaMaxParClient() > request.quantiteTotale()){
            throw new BusinessRuleException("le quota par client ne peut pad depasser la qauntite total !!");
        }
    }

    private void checkNomUnique(UUID eventId,String nom){
        if (categorieBilletRepository.existsByEventIdAndNomIgnoreCase(eventId,nom)){
            throw new BusinessRuleException("une category nommer \"" + nom + "\" exists deja pour cet event");
        }
    }


}
