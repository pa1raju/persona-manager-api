package com.acme.personamanager.service;

import com.acme.personamanager.domain.*;
import com.acme.personamanager.repo.*;
import com.acme.personamanager.web.dto.AccessRequest;
import com.acme.personamanager.web.error.ConflictException;
import com.acme.personamanager.web.error.ForbiddenException;
import com.acme.personamanager.web.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Enrollment + access-request workflow. Hierarchy: READER < MAKER < CHECKER.
 *   - READER requests auto-approve and immediately create/upgrade enrollment.
 *   - MAKER/CHECKER requests must be strictly higher than the user's current
 *     role and require approval by a different user (4-eyes).
 */
@Service
public class EnrollmentService {

    private final PersonaEnrollmentRepository enrollmentRepo;
    private final EnrollmentRequestRepository requestRepo;
    private final PersonaRepository personaRepo;
    private final CurrentUser currentUser;

    public EnrollmentService(PersonaEnrollmentRepository enrollmentRepo,
                             EnrollmentRequestRepository requestRepo,
                             PersonaRepository personaRepo,
                             CurrentUser currentUser) {
        this.enrollmentRepo = enrollmentRepo;
        this.requestRepo = requestRepo;
        this.personaRepo = personaRepo;
        this.currentUser = currentUser;
    }

    public record RequestResult(boolean ok, String reason,
                                EnrollmentRequest request, PersonaEnrollment enrollment) {}

    @Transactional
    public RequestResult requestEnrollment(String personaId, AccessRequest req) {
        requirePersona(personaId);
        PersonaRole desired = req.role();
        PersonaRole current = myRoleFor(personaId);

        if (current != null && !desired.isHigherThan(current)) {
            return new RequestResult(false,
                "You already have " + current + " (or higher) access to this persona.",
                null, null);
        }

        // Block duplicate pending requests
        Optional<EnrollmentRequest> existing = requestRepo
            .findFirstByUserIdAndPersonaIdAndStatusOrderByCreatedAtDesc(
                currentUser.id(), personaId, RequestStatus.PENDING);
        if (existing.isPresent()) {
            return new RequestResult(false,
                "You already have a pending request for this persona.",
                existing.get(), null);
        }

        EnrollmentRequest er = EnrollmentRequest.builder()
            .userId(currentUser.id())
            .personaId(personaId)
            .requestedRole(desired)
            .status(RequestStatus.PENDING)
            .reason(req.reason())
            .build();

        if (desired == PersonaRole.READER) {
            // Auto-approve READER
            er.setStatus(RequestStatus.APPROVED);
            er.setReviewedBy(currentUser.id());
            er.setReviewedAt(Instant.now());
            er = requestRepo.save(er);
            PersonaEnrollment e = applyRole(currentUser.id(), personaId, PersonaRole.READER,
                                            currentUser.id());
            return new RequestResult(true, "Reader access granted.", er, e);
        }

        er = requestRepo.save(er);
        return new RequestResult(true, "Request submitted for approval.", er, null);
    }

    /** Approval-inbox: pending access requests NOT submitted by the current user. */
    @Transactional(readOnly = true)
    public List<EnrollmentRequest> pendingForApproval() {
        return requestRepo.findByStatusAndUserIdNotOrderByCreatedAtDesc(
            RequestStatus.PENDING, currentUser.id());
    }

    @Transactional
    public EnrollmentRequest approveRequest(String requestId, String comment) {
        EnrollmentRequest r = requestRepo.findById(requestId)
            .orElseThrow(() -> new NotFoundException("Request not found: " + requestId));
        if (r.getStatus() != RequestStatus.PENDING)
            throw new ConflictException("Request is not pending");
        if (r.getUserId().equals(currentUser.id()))
            throw new ForbiddenException("Cannot approve your own request");
        requireAdminOrChecker(r.getPersonaId());

        applyRole(r.getUserId(), r.getPersonaId(), r.getRequestedRole(), currentUser.id());

        r.setStatus(RequestStatus.APPROVED);
        r.setReviewedBy(currentUser.id());
        r.setReviewedAt(Instant.now());
        return requestRepo.save(r);
    }

    @Transactional
    public EnrollmentRequest rejectRequest(String requestId, String comment) {
        EnrollmentRequest r = requestRepo.findById(requestId)
            .orElseThrow(() -> new NotFoundException("Request not found: " + requestId));
        if (r.getStatus() != RequestStatus.PENDING)
            throw new ConflictException("Request is not pending");
        if (r.getUserId().equals(currentUser.id()))
            throw new ForbiddenException("Cannot reject your own request");
        requireAdminOrChecker(r.getPersonaId());

        r.setStatus(RequestStatus.REJECTED);
        r.setReviewedBy(currentUser.id());
        r.setReviewedAt(Instant.now());
        return requestRepo.save(r);
    }

    @Transactional(readOnly = true)
    public List<PersonaEnrollment> membersOf(String personaId) {
        requirePersona(personaId);
        return enrollmentRepo.findByPersonaId(personaId);
    }

    @Transactional(readOnly = true)
    public Optional<PersonaEnrollment> myEnrollment(String personaId) {
        return enrollmentRepo.findByUserIdAndPersonaId(currentUser.id(), personaId);
    }

    @Transactional(readOnly = true)
    public Optional<EnrollmentRequest> myPendingRequest(String personaId) {
        return requestRepo.findFirstByUserIdAndPersonaIdAndStatusOrderByCreatedAtDesc(
            currentUser.id(), personaId, RequestStatus.PENDING);
    }

    /** Admin-only: revoke a user's enrollment (also reuses for downgrade). */
    @Transactional
    public void revoke(String enrollmentId) {
        if (!currentUser.isAdmin())
            throw new ForbiddenException("Admin role required");
        if (!enrollmentRepo.existsById(enrollmentId))
            throw new NotFoundException("Enrollment not found: " + enrollmentId);
        enrollmentRepo.deleteById(enrollmentId);
    }

    /** Admin-only: change a user's role on a persona (any direction). */
    @Transactional
    public PersonaEnrollment adminSetRole(String userId, String personaId, PersonaRole role) {
        if (!currentUser.isAdmin())
            throw new ForbiddenException("Admin role required");
        requirePersona(personaId);
        return applyRole(userId, personaId, role, currentUser.id());
    }

    // -------- helpers --------

    /** Upsert role: update if higher than existing, otherwise create. */
    private PersonaEnrollment applyRole(String userId, String personaId,
                                        PersonaRole role, String grantedBy) {
        Optional<PersonaEnrollment> existing =
            enrollmentRepo.findByUserIdAndPersonaId(userId, personaId);
        if (existing.isPresent()) {
            PersonaEnrollment e = existing.get();
            e.setRole(role);
            e.setGrantedBy(grantedBy);
            e.setGrantedAt(Instant.now());
            return enrollmentRepo.save(e);
        }
        PersonaEnrollment e = PersonaEnrollment.builder()
            .userId(userId)
            .personaId(personaId)
            .role(role)
            .grantedBy(grantedBy)
            .build();
        return enrollmentRepo.save(e);
    }

    private void requirePersona(String personaId) {
        if (!personaRepo.existsById(personaId))
            throw new NotFoundException("Persona not found: " + personaId);
    }

    private PersonaRole myRoleFor(String personaId) {
        return enrollmentRepo.findByUserIdAndPersonaId(currentUser.id(), personaId)
            .map(PersonaEnrollment::getRole).orElse(null);
    }

    private void requireAdminOrChecker(String personaId) {
        if (currentUser.isAdmin()) return;
        PersonaRole r = myRoleFor(personaId);
        if (r == null || !r.isAtLeast(PersonaRole.CHECKER))
            throw new ForbiddenException("Checker role required to review requests");
    }
}
