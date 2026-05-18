package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.EnrollmentRequest;
import com.acme.personamanager.domain.PersonaRole;
import com.acme.personamanager.domain.RequestStatus;

import java.time.Instant;

public record EnrollmentRequestDto(
    String id, String userId, String personaId, PersonaRole requestedRole,
    RequestStatus status, String reason,
    String reviewedBy, Instant reviewedAt, Instant createdAt
) {
    public static EnrollmentRequestDto from(EnrollmentRequest r) {
        return new EnrollmentRequestDto(
            r.getId(), r.getUserId(), r.getPersonaId(), r.getRequestedRole(),
            r.getStatus(), r.getReason(),
            r.getReviewedBy(), r.getReviewedAt(), r.getCreatedAt());
    }
}
