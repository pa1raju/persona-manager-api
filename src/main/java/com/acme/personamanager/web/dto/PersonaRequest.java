package com.acme.personamanager.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PersonaRequest(
    @NotBlank @Size(max = 200) String name,
    @Size(max = 2000) String description
) {}
