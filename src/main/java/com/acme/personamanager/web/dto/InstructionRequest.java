package com.acme.personamanager.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstructionRequest(
    @NotBlank @Size(max = 200) String name,
    @Size(max = 4000) String description
) {}
