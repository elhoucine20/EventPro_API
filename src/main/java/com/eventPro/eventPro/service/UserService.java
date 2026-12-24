package com.eventPro.eventPro.service;

import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.exception.ResourceNotFoundException;
import com.eventPro.eventPro.mapper.user.UserMapper;
import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Lecture des utilisateurs : la creation des comptes est geree par Keycloak
// (la ligne locale est creee a la premiere requete, voir UserProvisioningService)
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user introuvable " + id));
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return userMapper.mapToAll(userRepository.findAll());
    }
}