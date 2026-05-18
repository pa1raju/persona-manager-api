package com.acme.personamanager.web;

import com.acme.personamanager.domain.PersonaRole;
import com.acme.personamanager.service.EnrollmentService;
import com.acme.personamanager.service.EnrollmentService.RequestResult;
import com.acme.personamanager.web.dto.AccessRequest;
import com.acme.personamanager.web.dto.EnrollmentDto;
import com.acme.personamanager.web.dto.EnrollmentRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) { this.service = service; }

    /** Members enrolled in a persona. */
    @GetMapping("/personas/{personaId}/members")
    public List<EnrollmentDto> members(@PathVariable String personaId) {
        return service.membersOf(personaId).stream().map(EnrollmentDto::from).toList();
    }

    /** Current user's enrollment + any pending request for a persona. */
    @GetMapping("/personas/{personaId}/access/me")
    public Map<String, Object> myAccess(@PathVariable String personaId) {
        Map<String, Object> out = new HashMap<>();
        out.put("enrollment", service.myEnrollment(personaId).map(EnrollmentDto::from).orElse(null));
        out.put("pendingRequest",
            service.myPendingRequest(personaId).map(EnrollmentRequestDto::from).orElse(null));
        return out;
    }

    /** Request access to a persona. READER auto-approves; MAKER/CHECKER queue for approval. */
    @PostMapping("/personas/{personaId}/access/request")
    public ResponseEntity<Map<String, Object>> request(@PathVariable String personaId,
                                                       @Valid @RequestBody AccessRequest req) {
        RequestResult r = service.requestEnrollment(personaId, req);
        Map<String, Object> body = new HashMap<>();
        body.put("ok", r.ok());
        body.put("reason", r.reason());
        body.put("request", r.request() == null ? null : EnrollmentRequestDto.from(r.request()));
        body.put("enrollment", r.enrollment() == null ? null : EnrollmentDto.from(r.enrollment()));
        return ResponseEntity.status(r.ok() ? 200 : 409).body(body);
    }

    /** Admin: revoke a member's enrollment. */
    @DeleteMapping("/enrollments/{enrollmentId}")
    public ResponseEntity<Void> revoke(@PathVariable String enrollmentId) {
        service.revoke(enrollmentId);
        return ResponseEntity.noContent().build();
    }

    /** Admin: set a user's role on a persona (any direction; bypasses approval). */
    @PutMapping("/personas/{personaId}/members/{userId}")
    public EnrollmentDto adminSetRole(@PathVariable String personaId,
                                      @PathVariable String userId,
                                      @RequestParam PersonaRole role) {
        return EnrollmentDto.from(service.adminSetRole(userId, personaId, role));
    }
}
