package com.acme.personamanager.service;

import com.acme.personamanager.domain.*;
import com.acme.personamanager.repo.*;
import com.acme.personamanager.web.dto.InstructionRequest;
import com.acme.personamanager.web.error.ConflictException;
import com.acme.personamanager.web.error.ForbiddenException;
import com.acme.personamanager.web.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InstructionService {

    private final InstructionRepository instructionRepo;
    private final InstructionAuditRepository auditRepo;
    private final PersonaRepository personaRepo;
    private final PersonaEnrollmentRepository enrollmentRepo;
    private final CurrentUser currentUser;

    public InstructionService(InstructionRepository instructionRepo,
                              InstructionAuditRepository auditRepo,
                              PersonaRepository personaRepo,
                              PersonaEnrollmentRepository enrollmentRepo,
                              CurrentUser currentUser) {
        this.instructionRepo = instructionRepo;
        this.auditRepo = auditRepo;
        this.personaRepo = personaRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<Instruction> listForPersona(String personaId) {
        requirePersona(personaId);
        return instructionRepo.findByPersonaIdOrderByName(personaId);
    }

    @Transactional
    public InstructionAudit proposeCreate(String personaId, InstructionRequest req) {
        requirePersona(personaId);
        requireAtLeastMaker(personaId);
        InstructionAudit a = InstructionAudit.builder()
            .personaId(personaId)
            .action(AuditAction.CREATE)
            .afterName(req.name())
            .afterDescription(req.description())
            .status(RequestStatus.PENDING)
            .proposedBy(currentUser.id())
            .build();
        return auditRepo.save(a);
    }

    @Transactional
    public InstructionAudit proposeUpdate(String instructionId, InstructionRequest req) {
        Instruction current = instructionRepo.findById(instructionId)
            .orElseThrow(() -> new NotFoundException("Instruction not found: " + instructionId));
        requireAtLeastMaker(current.getPersonaId());
        InstructionAudit a = InstructionAudit.builder()
            .personaId(current.getPersonaId())
            .instructionId(instructionId)
            .action(AuditAction.UPDATE)
            .beforeName(current.getName())
            .beforeDescription(current.getDescription())
            .afterName(req.name())
            .afterDescription(req.description())
            .status(RequestStatus.PENDING)
            .proposedBy(currentUser.id())
            .build();
        return auditRepo.save(a);
    }

    @Transactional
    public InstructionAudit proposeDelete(String instructionId) {
        Instruction current = instructionRepo.findById(instructionId)
            .orElseThrow(() -> new NotFoundException("Instruction not found: " + instructionId));
        requireAtLeastMaker(current.getPersonaId());
        InstructionAudit a = InstructionAudit.builder()
            .personaId(current.getPersonaId())
            .instructionId(instructionId)
            .action(AuditAction.DELETE)
            .beforeName(current.getName())
            .beforeDescription(current.getDescription())
            .status(RequestStatus.PENDING)
            .proposedBy(currentUser.id())
            .build();
        return auditRepo.save(a);
    }

    /** Approve a pending change. Enforces 4-eyes (proposer != reviewer) and CHECKER role. */
    @Transactional
    public InstructionAudit approveChange(String auditId, String comment) {
        InstructionAudit a = auditRepo.findById(auditId)
            .orElseThrow(() -> new NotFoundException("Change not found: " + auditId));
        if (a.getStatus() != RequestStatus.PENDING)
            throw new ConflictException("Change is not pending");
        if (a.getProposedBy().equals(currentUser.id()))
            throw new ForbiddenException("Cannot approve your own change");
        requireChecker(a.getPersonaId());

        switch (a.getAction()) {
            case CREATE -> {
                Instruction created = Instruction.builder()
                    .personaId(a.getPersonaId())
                    .name(a.getAfterName())
                    .description(a.getAfterDescription())
                    .build();
                created = instructionRepo.save(created);
                a.setInstructionId(created.getId());
            }
            case UPDATE -> {
                Instruction current = instructionRepo.findById(a.getInstructionId())
                    .orElseThrow(() -> new NotFoundException("Instruction missing: " + a.getInstructionId()));
                current.setName(a.getAfterName());
                current.setDescription(a.getAfterDescription());
                current.setVersion(current.getVersion() + 1);
                current.setUpdatedAt(Instant.now());
                instructionRepo.save(current);
            }
            case DELETE -> instructionRepo.deleteById(a.getInstructionId());
        }

        a.setStatus(RequestStatus.APPROVED);
        a.setReviewedBy(currentUser.id());
        a.setReviewedAt(Instant.now());
        a.setReviewComment(comment);
        return auditRepo.save(a);
    }

    @Transactional
    public InstructionAudit rejectChange(String auditId, String comment) {
        InstructionAudit a = auditRepo.findById(auditId)
            .orElseThrow(() -> new NotFoundException("Change not found: " + auditId));
        if (a.getStatus() != RequestStatus.PENDING)
            throw new ConflictException("Change is not pending");
        if (a.getProposedBy().equals(currentUser.id()))
            throw new ForbiddenException("Cannot reject your own change");
        requireChecker(a.getPersonaId());

        a.setStatus(RequestStatus.REJECTED);
        a.setReviewedBy(currentUser.id());
        a.setReviewedAt(Instant.now());
        a.setReviewComment(comment);
        return auditRepo.save(a);
    }

    /** Approval inbox: pending changes NOT proposed by the current user. */
    @Transactional(readOnly = true)
    public List<InstructionAudit> pendingForApproval() {
        return auditRepo.findByStatusAndProposedByNotOrderByProposedAtDesc(
            RequestStatus.PENDING, currentUser.id());
    }

    @Transactional(readOnly = true)
    public List<InstructionAudit> activityForPersona(String personaId, RequestStatus status) {
        requirePersona(personaId);
        if (status == null) return auditRepo.findByPersonaIdOrderByProposedAtDesc(personaId);
        return auditRepo.findByPersonaIdAndStatusOrderByProposedAtDesc(personaId, status);
    }

    @Transactional(readOnly = true)
    public long pendingCountForPersona(String personaId) {
        return auditRepo.countByPersonaIdAndStatus(personaId, RequestStatus.PENDING);
    }

    // -------- helpers --------

    private void requirePersona(String personaId) {
        if (!personaRepo.existsById(personaId))
            throw new NotFoundException("Persona not found: " + personaId);
    }

    private PersonaRole myRoleFor(String personaId) {
        return enrollmentRepo.findByUserIdAndPersonaId(currentUser.id(), personaId)
            .map(PersonaEnrollment::getRole).orElse(null);
    }

    private void requireAtLeastMaker(String personaId) {
        if (currentUser.isAdmin()) return;
        PersonaRole r = myRoleFor(personaId);
        if (r == null || !r.isAtLeast(PersonaRole.MAKER))
            throw new ForbiddenException("Maker role required for this persona");
    }

    private void requireChecker(String personaId) {
        if (currentUser.isAdmin()) return;
        PersonaRole r = myRoleFor(personaId);
        if (r == null || !r.isAtLeast(PersonaRole.CHECKER))
            throw new ForbiddenException("Checker role required for this persona");
    }
}
