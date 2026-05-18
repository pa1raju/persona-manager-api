package com.acme.personamanager.web.dto;

import com.acme.personamanager.domain.AuditAction;
import com.acme.personamanager.domain.InstructionAudit;
import com.acme.personamanager.domain.RequestStatus;

import java.time.Instant;

public record InstructionAuditDto(
    String id,
    String personaId,
    String instructionId,
    AuditAction action,
    InstructionSnapshot before,
    InstructionSnapshot after,
    RequestStatus status,
    String proposedBy,
    Instant proposedAt,
    String reviewedBy,
    Instant reviewedAt,
    String reviewComment
) {
    public record InstructionSnapshot(String name, String description) {}

    public static InstructionAuditDto from(InstructionAudit a) {
        InstructionSnapshot before = (a.getBeforeName() != null || a.getBeforeDescription() != null)
            ? new InstructionSnapshot(a.getBeforeName(), a.getBeforeDescription()) : null;
        InstructionSnapshot after  = (a.getAfterName() != null || a.getAfterDescription() != null)
            ? new InstructionSnapshot(a.getAfterName(), a.getAfterDescription()) : null;
        return new InstructionAuditDto(
            a.getId(), a.getPersonaId(), a.getInstructionId(), a.getAction(),
            before, after, a.getStatus(),
            a.getProposedBy(), a.getProposedAt(),
            a.getReviewedBy(), a.getReviewedAt(), a.getReviewComment()
        );
    }
}
