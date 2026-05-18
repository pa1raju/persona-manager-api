package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.User;

public record UserDto(String id, String name, String email, boolean isAdmin) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.isAdmin());
    }
}
