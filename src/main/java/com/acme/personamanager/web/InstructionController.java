package com.acme.personamanager.web;

import com.acme.personamanager.domain.RequestStatus;
import com.acme.personamanager.service.InstructionService;
import com.acme.personamanager.web.dto.InstructionAuditDto;
import com.acme.personamanager.web.dto.InstructionDto;
import com.acme.personamanager.web.dto.InstructionRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InstructionController {

    private final InstructionService service;

    public InstructionController(InstructionService service) { this.service = service; }

    @GetMapping("/personas/{personaId}/instructions")
    public List<InstructionDto> list(@PathVariable String personaId) {
        return service.listForPersona(personaId).stream().map(InstructionDto::from).toList();
    }

    @PostMapping("/personas/{personaId}/instructions")
    public InstructionAuditDto proposeCreate(@PathVariable String personaId,
                                             @Valid @RequestBody InstructionRequest req) {
        return InstructionAuditDto.from(service.proposeCreate(personaId, req));
    }

    @PutMapping("/instructions/{instructionId}")
    public InstructionAuditDto proposeUpdate(@PathVariable String instructionId,
                                             @Valid @RequestBody InstructionRequest req) {
        return InstructionAuditDto.from(service.proposeUpdate(instructionId, req));
    }

    @DeleteMapping("/instructions/{instructionId}")
    public InstructionAuditDto proposeDelete(@PathVariable String instructionId) {
        return InstructionAuditDto.from(service.proposeDelete(instructionId));
    }

    /** Activity feed for a persona; optional status filter. */
    @GetMapping("/personas/{personaId}/changes")
    public List<InstructionAuditDto> activity(@PathVariable String personaId,
                                              @RequestParam(required = false) RequestStatus status) {
        return service.activityForPersona(personaId, status).stream()
            .map(InstructionAuditDto::from).toList();
    }

    @GetMapping("/personas/{personaId}/changes/pending-count")
    public Map<String, Long> pendingCount(@PathVariable String personaId) {
        return Map.of("count", service.pendingCountForPersona(personaId));
    }
}
