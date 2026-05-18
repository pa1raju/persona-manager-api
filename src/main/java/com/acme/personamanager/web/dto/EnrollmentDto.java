package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.PersonaEnrollment;
import com.acme.personamanager.domain.PersonaRole;

import java.time.Instant;

public record EnrollmentDto(
    String id, String userId, String personaId, PersonaRole role,
    String grantedBy, Instant grantedAt
) {
    public static EnrollmentDto from(PersonaEnrollment e) {
        return new EnrollmentDto(e.getId(), e.getUserId(), e.getPersonaId(),
            e.getRole(), e.getGrantedBy(), e.getGrantedAt());
    }
}
