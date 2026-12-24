package com.eventPro.eventPro.controller;

import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    @GetMapping("/users/{id}")
    @Operation(summary = "Lister by id")
    public UserResponse getById(@PathVariable UUID id){
        return userService.getById(id);
    }
    @GetMapping("/users")
    public List<UserResponse> getAll(){
        return userService.getAll();
    }
}
