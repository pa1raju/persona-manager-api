package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.PersonaRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccessRequest(
    @NotNull PersonaRole role,
    @Size(max = 1000) String reason
) {}
