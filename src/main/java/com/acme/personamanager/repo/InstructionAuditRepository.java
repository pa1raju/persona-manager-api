package com.acme.personamanager.repo;

import com.acme.personamanager.domain.InstructionAudit;
import com.acme.personamanager.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructionAuditRepository extends JpaRepository<InstructionAudit, String> {

    /** Approval-inbox query: pending changes NOT proposed by the given user. */
    List<InstructionAudit> findByStatusAndProposedByNotOrderByProposedAtDesc(
        RequestStatus status, String proposedBy);

    List<InstructionAudit> findByPersonaIdOrderByProposedAtDesc(String personaId);

    List<InstructionAudit> findByPersonaIdAndStatusOrderByProposedAtDesc(
        String personaId, RequestStatus status);

    long countByPersonaIdAndStatus(String personaId, RequestStatus status);

    void deleteByPersonaId(String personaId);
}
