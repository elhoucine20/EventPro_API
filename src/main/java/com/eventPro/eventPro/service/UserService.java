package com.eventPro.eventPro.service;

import com.eventPro.eventPro.dto.user.RegisterClientRequest;
import com.eventPro.eventPro.dto.user.RegisterOrganisateurRequest;
import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.exception.EmailAlreadyUsedException;
import com.eventPro.eventPro.exception.ResourceNotFoundException;
import com.eventPro.eventPro.mapper.user.UserMapper;
import com.eventPro.eventPro.model.User;
import com.eventPro.eventPro.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // PasswordEncoder
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerClient(RegisterClientRequest request){
        String email = request.email().trim().toLowerCase();
        checkEmailAvailable(email);
        String hashPassword = passwordEncoder.encode(request.password());
        User user = userMapper.toClient(request,hashPassword);
        user.setEmail(email);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse registerOrganisateur(RegisterOrganisateurRequest request){
        String email = request.email().trim().toLowerCase();
        checkEmailAvailable(email);
        String hashPassword = passwordEncoder.encode(request.password());
        User user = userMapper.toOrganisateur(request, hashPassword);
        user.setEmail(email);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("user introuvable "+id));
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll(){
         List<User> users = userRepository.findAll();
                //.orElseThrow(()->new ResourceNotFoundException("user introuvable "+id));
        return userMapper.mapToAll(users);
    }

    private void checkEmailAvailable(String email){
        if (userRepository.existsByEmail(email)){
            throw new EmailAlreadyUsedException(email);
        }
    }

}
