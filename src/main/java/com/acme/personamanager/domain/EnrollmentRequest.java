package com.acme.personamanager.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ENROLLMENT_REQUESTS")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EnrollmentRequest {
    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "USER_ID", nullable = false, length = 64)
    private String userId;

    @Column(name = "PERSONA_ID", nullable = false, length = 64)
    private String personaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "REQUESTED_ROLE", nullable = false, length = 16)
    private PersonaRole requestedRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 16)
    private RequestStatus status;

    @Column(name = "REASON", length = 1000)
    private String reason;

    @Column(name = "REVIEWED_BY", length = 64)
    private String reviewedBy;

    @Column(name = "REVIEWED_AT")
    private Instant reviewedAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (createdAt == null) createdAt = Instant.now();
        if (status == null) status = RequestStatus.PENDING;
    }
}
