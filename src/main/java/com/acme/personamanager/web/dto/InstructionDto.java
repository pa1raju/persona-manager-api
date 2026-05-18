package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.Instruction;

import java.time.Instant;

public record InstructionDto(
    String id, String personaId, String name, String description,
    int version, Instant updatedAt
) {
    public static InstructionDto from(Instruction i) {
        return new InstructionDto(i.getId(), i.getPersonaId(), i.getName(),
            i.getDescription(), i.getVersion(), i.getUpdatedAt());
    }
}
