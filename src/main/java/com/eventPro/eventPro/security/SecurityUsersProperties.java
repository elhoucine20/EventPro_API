package com.eventPro.eventPro.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "eventpro.security")
public record SecurityUsersProperties(List<TestUser> users) {

    public SecurityUsersProperties {
        if (users == null) users = List.of();
    }

    public record TestUser(String username, String password, String role) {}
}