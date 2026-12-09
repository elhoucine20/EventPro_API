package com.eventPro.eventPro.service;

import com.eventPro.eventPro.dto.user.RegisterClientRequest;
import com.eventPro.eventPro.dto.user.RegisterOrganisateurRequest;
import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.exception.EmailAlreadyUsedException;
import com.eventPro.eventPro.exception.ResourceNotFoundException;
import com.eventPro.eventPro.mapper.user.UserMapper;
import com.eventPro.eventPro.model.Client;
import com.eventPro.eventPro.model.Organisateur;
import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Mockito cree les @Mock avant chaque test
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService; // le vrai service, avec les faux repository/mapper dedans

    // ---------- petits helpers (comme OneUser() avant) ----------
    private UserResponse OneResponse() {
        return mock(UserResponse.class);
    }

    // =====================================================================
    // registerClient
    // =====================================================================
    @Test
    void registerClient_valide_hashLePasswordEtSauvegarde() {
        // ARRANGE
        RegisterClientRequest request =
                new RegisterClientRequest("lahcen", "lahcen@gmail.com", "12345678", "0612345678");
        Client client = mock(Client.class);
        UserResponse response = OneResponse();

        // l'email n'existe pas (Mockito retourne false par defaut, je le mets pour etre clair)
        when(userRepository.existsByEmail("lahcen@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("hash123");
        when(userMapper.toClient(request, "hash123")).thenReturn(client);
        when(userRepository.save(client)).thenReturn(client);
        when(userMapper.toResponse(client)).thenReturn(response);

        // ACT
        UserResponse result = userService.registerClient(request);

        // ASSERT
        assertSame(response, result);                       // le service retourne la reponse du mapper
        verify(passwordEncoder).encode("12345678"); // le password est hashe avec le salt
        verify(userRepository).save(client);                // le client est sauvegarde
    }

    @Test
    void registerClient_emailDejaUtilise_exceptionEtRienNEstSauvegarde() {
        // ARRANGE
        RegisterClientRequest request =
                new RegisterClientRequest("lahcen", "lahcen@gmail.com", "12345678", "0612345678");
        when(userRepository.existsByEmail("lahcen@gmail.com")).thenReturn(true);

        // ACT + ASSERT
        assertThrows(EmailAlreadyUsedException.class, () -> userService.registerClient(request));

        verify(userRepository, never()).save(any());          // jamais sauvegarde
    }

    // =====================================================================
    // registerOrganisateur
    // =====================================================================
    @Test
    void registerOrganisateur_valide_hashLePasswordEtSauvegarde() {
        // ARRANGE  (ordre suppose : name, email, password, nomOrganisation)
        RegisterOrganisateurRequest request =
                new RegisterOrganisateurRequest("lahcen", "orga@gmail.com", "12345678", "PayEvents");
        Organisateur orga = mock(Organisateur.class);
        UserResponse response = OneResponse();

        when(passwordEncoder.encode("12345678")).thenReturn("hash123");
        when(userMapper.toOrganisateur(request, "hash123")).thenReturn(orga);
        when(userRepository.save(orga)).thenReturn(orga);
        when(userMapper.toResponse(orga)).thenReturn(response);

        // ACT
        UserResponse result = userService.registerOrganisateur(request);

        // ASSERT
        assertSame(response, result);
        verify(userRepository).save(orga);
    }

    @Test
    void registerOrganisateur_emailDejaUtilise_exceptionEtRienNEstSauvegarde() {
        // ARRANGE
        RegisterOrganisateurRequest request =
                new RegisterOrganisateurRequest("lahcen", "orga@gmail.com", "12345678", "PayEvents");
        when(userRepository.existsByEmail("orga@gmail.com")).thenReturn(true);

        // ACT + ASSERT
        assertThrows(EmailAlreadyUsedException.class, () -> userService.registerOrganisateur(request));

        verify(userRepository, never()).save(any());
    }


    // =====================================================================
    // getById
    // =====================================================================
    @Test
    void getById_existant_retourneLaReponse() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        User user = mock(User.class);
        UserResponse response = OneResponse();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        // ACT + ASSERT
        assertSame(response, userService.getById(id));  // assertSame => le meme objet
    }

    @Test
    void getById_inexistant_ResourceNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(ResourceNotFoundException.class, () -> userService.getById(id));
    }

    // =====================================================================
    // getAll
    // =====================================================================
    @Test
    void getAll_retourneLesUtilisateursMappes() {
        // ARRANGE
        List<User> users = List.of(mock(User.class), mock(User.class));
        List<UserResponse> responses = List.of(OneResponse(), OneResponse());
        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.mapToAll(users)).thenReturn(responses);

        // ACT
        List<UserResponse> result = userService.getAll();

        // ASSERT
        assertEquals(2, result.size());
        assertSame(responses, result);
    }

    @Test
    void getAll_aucunUtilisateur_listeVide() {
        // ARRANGE
        when(userRepository.findAll()).thenReturn(List.of());
        when(userMapper.mapToAll(List.of())).thenReturn(List.of());

        // ACT + ASSERT
        assertTrue(userService.getAll().isEmpty());
    }
}