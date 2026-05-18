package com.acme.personamanager.web;

import com.acme.personamanager.service.EnrollmentService;
import com.acme.personamanager.service.InstructionService;
import com.acme.personamanager.web.dto.EnrollmentRequestDto;
import com.acme.personamanager.web.dto.InstructionAuditDto;
import com.acme.personamanager.web.dto.ReviewRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Approval inbox endpoints. Lists deliberately exclude items proposed by the
 * current user (4-eyes) — backend filter + endpoint-level guard.
 */
@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final InstructionService instructionService;
    private final EnrollmentService enrollmentService;

    public ApprovalController(InstructionService instructionService,
                              EnrollmentService enrollmentService) {
        this.instructionService = instructionService;
        this.enrollmentService = enrollmentService;
    }

    // --- Instruction change approvals ---

    @GetMapping("/changes")
    public List<InstructionAuditDto> pendingChanges() {
        return instructionService.pendingForApproval().stream()
            .map(InstructionAuditDto::from).toList();
    }

    @PostMapping("/changes/{auditId}/approve")
    public InstructionAuditDto approveChange(@PathVariable String auditId,
                                             @Valid @RequestBody(required = false) ReviewRequest body) {
        String comment = body == null ? null : body.comment();
        return InstructionAuditDto.from(instructionService.approveChange(auditId, comment));
    }

    @PostMapping("/changes/{auditId}/reject")
    public InstructionAuditDto rejectChange(@PathVariable String auditId,
                                            @Valid @RequestBody(required = false) ReviewRequest body) {
        String comment = body == null ? null : body.comment();
        return InstructionAuditDto.from(instructionService.rejectChange(auditId, comment));
    }

    // --- Access (enrollment) request approvals ---

    @GetMapping("/access")
    public List<EnrollmentRequestDto> pendingAccess() {
        return enrollmentService.pendingForApproval().stream()
            .map(EnrollmentRequestDto::from).toList();
    }

    @PostMapping("/access/{requestId}/approve")
    public EnrollmentRequestDto approveAccess(@PathVariable String requestId,
                                              @Valid @RequestBody(required = false) ReviewRequest body) {
        String comment = body == null ? null : body.comment();
        return EnrollmentRequestDto.from(enrollmentService.approveRequest(requestId, comment));
    }

    @PostMapping("/access/{requestId}/reject")
    public EnrollmentRequestDto rejectAccess(@PathVariable String requestId,
                                             @Valid @RequestBody(required = false) ReviewRequest body) {
        String comment = body == null ? null : body.comment();
        return EnrollmentRequestDto.from(enrollmentService.rejectRequest(requestId, comment));
    }
}
