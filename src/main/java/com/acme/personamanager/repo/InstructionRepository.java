package com.acme.personamanager.repo;

import com.acme.personamanager.domain.Instruction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructionRepository extends JpaRepository<Instruction, String> {
    List<Instruction> findByPersonaIdOrderByName(String personaId);
    void deleteByPersonaId(String personaId);
}
