package com.acme.personamanager.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "PERSONA_ENROLLMENTS",
    uniqueConstraints = @UniqueConstraint(name = "UQ_ENROLL_USER_PERSONA",
                                          columnNames = {"USER_ID", "PERSONA_ID"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PersonaEnrollment {
    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "USER_ID", nullable = false, length = 64)
    private String userId;

    @Column(name = "PERSONA_ID", nullable = false, length = 64)
    private String personaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE", nullable = false, length = 16)
    private PersonaRole role;

    @Column(name = "GRANTED_BY", nullable = false, length = 64)
    private String grantedBy;

    @Column(name = "GRANTED_AT", nullable = false)
    private Instant grantedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (grantedAt == null) grantedAt = Instant.now();
    }
}
