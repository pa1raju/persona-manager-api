package com.acme.personamanager.repo;

import com.acme.personamanager.domain.PersonaEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonaEnrollmentRepository extends JpaRepository<PersonaEnrollment, String> {
    Optional<PersonaEnrollment> findByUserIdAndPersonaId(String userId, String personaId);
    List<PersonaEnrollment> findByPersonaId(String personaId);
    List<PersonaEnrollment> findByUserId(String userId);
    void deleteByPersonaId(String personaId);
}
