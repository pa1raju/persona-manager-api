package com.acme.personamanager.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Pending / historic instruction-level change. CREATEs have only `after`;
 * DELETEs have only `before`; UPDATEs have both.
 */
@Entity
@Table(name = "INSTRUCTION_AUDIT")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InstructionAudit {
    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "PERSONA_ID", nullable = false, length = 64)
    private String personaId;

    @Column(name = "INSTRUCTION_ID", length = 64)
    private String instructionId;          // null for CREATE

    @Enumerated(EnumType.STRING)
    @Column(name = "ACTION", nullable = false, length = 16)
    private AuditAction action;

    @Column(name = "BEFORE_NAME", length = 200)
    private String beforeName;

    @Column(name = "BEFORE_DESCRIPTION", length = 4000)
    private String beforeDescription;

    @Column(name = "AFTER_NAME", length = 200)
    private String afterName;

    @Column(name = "AFTER_DESCRIPTION", length = 4000)
    private String afterDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 16)
    private RequestStatus status;

    @Column(name = "PROPOSED_BY", nullable = false, length = 64)
    private String proposedBy;

    @Column(name = "PROPOSED_AT", nullable = false)
    private Instant proposedAt;

    @Column(name = "REVIEWED_BY", length = 64)
    private String reviewedBy;

    @Column(name = "REVIEWED_AT")
    private Instant reviewedAt;

    @Column(name = "REVIEW_COMMENT", length = 1000)
    private String reviewComment;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (proposedAt == null) proposedAt = Instant.now();
        if (status == null) status = RequestStatus.PENDING;
    }
}
