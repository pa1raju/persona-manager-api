package com.acme.personamanager.web.dto;

import jakarta.validation.constraints.Size;

public record ReviewRequest(@Size(max = 1000) String comment) {}
