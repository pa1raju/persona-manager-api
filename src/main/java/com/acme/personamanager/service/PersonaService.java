package com.acme.personamanager.service;

import com.acme.personamanager.domain.*;
import com.acme.personamanager.repo.*;
import com.acme.personamanager.web.dto.PersonaRequest;
import com.acme.personamanager.web.error.ForbiddenException;
import com.acme.personamanager.web.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PersonaService {

    private final PersonaRepository personaRepo;
    private final InstructionRepository instructionRepo;
    private final PersonaEnrollmentRepository enrollmentRepo;
    private final InstructionAuditRepository auditRepo;
    private final CurrentUser currentUser;

    public PersonaService(PersonaRepository personaRepo,
                          InstructionRepository instructionRepo,
                          PersonaEnrollmentRepository enrollmentRepo,
                          InstructionAuditRepository auditRepo,
                          CurrentUser currentUser) {
        this.personaRepo = personaRepo;
        this.instructionRepo = instructionRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.auditRepo = auditRepo;
        this.currentUser = currentUser;
    }

    /** Personas visible to the current user: all if admin, else enrolled-in. */
    @Transactional(readOnly = true)
    public List<Persona> listForCurrentUser() {
        if (currentUser.isAdmin()) return personaRepo.findAllByOrderByUpdatedAtDesc();
        Set<String> ids = enrollmentRepo.findByUserId(currentUser.id()).stream()
            .map(PersonaEnrollment::getPersonaId).collect(Collectors.toSet());
        return personaRepo.findAllByOrderByUpdatedAtDesc().stream()
            .filter(p -> ids.contains(p.getId())).toList();
    }

    /** All personas (for "other personas" + admin listing). */
    @Transactional(readOnly = true)
    public List<Persona> listAll() {
        return personaRepo.findAllByOrderByUpdatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Persona get(String id) {
        return personaRepo.findById(id)
            .orElseThrow(() -> new NotFoundException("Persona not found: " + id));
    }

    @Transactional
    public Persona create(PersonaRequest req) {
        requireAdmin();
        Persona p = Persona.builder()
            .name(req.name())
            .description(req.description())
            .createdBy(currentUser.id())
            .build();
        return personaRepo.save(p);
    }

    @Transactional
    public Persona update(String id, PersonaRequest req) {
        requireAdmin();
        Persona p = get(id);
        p.setName(req.name());
        p.setDescription(req.description());
        p.setUpdatedAt(Instant.now());
        return personaRepo.save(p);
    }

    @Transactional
    public void delete(String id) {
        requireAdmin();
        if (!personaRepo.existsById(id)) throw new NotFoundException("Persona not found: " + id);
        instructionRepo.deleteByPersonaId(id);
        enrollmentRepo.deleteByPersonaId(id);
        auditRepo.deleteByPersonaId(id);
        personaRepo.deleteById(id);
    }

    private void requireAdmin() {
        if (!currentUser.isAdmin()) throw new ForbiddenException("Admin role required");
    }
}
