package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.Persona;

import java.time.Instant;

public record PersonaDto(
    String id, String name, String description,
    String createdBy, Instant createdAt, Instant updatedAt
) {
    public static PersonaDto from(Persona p) {
        return new PersonaDto(p.getId(), p.getName(), p.getDescription(),
            p.getCreatedBy(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
