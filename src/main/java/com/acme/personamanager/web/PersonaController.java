package com.acme.personamanager.web;

import com.acme.personamanager.service.PersonaService;
import com.acme.personamanager.web.dto.PersonaDto;
import com.acme.personamanager.web.dto.PersonaRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaService service;

    public PersonaController(PersonaService service) { this.service = service; }

    /** Personas visible to the current user. */
    @GetMapping
    public List<PersonaDto> mine() {
        return service.listForCurrentUser().stream().map(PersonaDto::from).toList();
    }

    /** Full catalog for the "other personas" UI section + admin listing. */
    @GetMapping("/all")
    public List<PersonaDto> all() {
        return service.listAll().stream().map(PersonaDto::from).toList();
    }

    @GetMapping("/{id}")
    public PersonaDto get(@PathVariable String id) {
        return PersonaDto.from(service.get(id));
    }

    @PostMapping
    public PersonaDto create(@Valid @RequestBody PersonaRequest req) {
        return PersonaDto.from(service.create(req));
    }

    @PutMapping("/{id}")
    public PersonaDto update(@PathVariable String id, @Valid @RequestBody PersonaRequest req) {
        return PersonaDto.from(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
