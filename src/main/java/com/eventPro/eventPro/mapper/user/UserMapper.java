package com.eventPro.eventPro.mapper.user;

import com.eventPro.eventPro.dto.user.UserResponse;
import com.eventPro.eventPro.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }

    public List<UserResponse> mapToAll(List<User> users) {
        return users.stream().map(this::toResponse).toList();
    }
}