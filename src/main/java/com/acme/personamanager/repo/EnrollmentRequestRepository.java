package com.acme.personamanager.repo;

import com.acme.personamanager.domain.EnrollmentRequest;
import com.acme.personamanager.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRequestRepository extends JpaRepository<EnrollmentRequest, String> {

    /** Approval-inbox query: pending requests NOT submitted by the given user. */
    List<EnrollmentRequest> findByStatusAndUserIdNotOrderByCreatedAtDesc(
        RequestStatus status, String userId);

    Optional<EnrollmentRequest> findFirstByUserIdAndPersonaIdAndStatusOrderByCreatedAtDesc(
        String userId, String personaId, RequestStatus status);

    List<EnrollmentRequest> findByUserIdAndPersonaIdOrderByCreatedAtDesc(
        String userId, String personaId);
}
