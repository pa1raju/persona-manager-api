package com.acme.personamanager.repo;

import com.acme.personamanager.domain.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PersonaRepository extends JpaRepository<Persona, String> {
    List<Persona> findAllByOrderByUpdatedAtDesc();
}
