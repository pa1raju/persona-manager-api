package com.acme.personamanager.seed;

import com.acme.personamanager.domain.*;
import com.acme.personamanager.repo.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotent demo seed. Mirrors the UI's seed users so the frontend's
 * X-User-Id values resolve out of the box.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final PersonaRepository personas;
    private final InstructionRepository instructions;
    private final PersonaEnrollmentRepository enrollments;

    public DataSeeder(UserRepository users,
                      PersonaRepository personas,
                      InstructionRepository instructions,
                      PersonaEnrollmentRepository enrollments) {
        this.users = users;
        this.personas = personas;
        this.instructions = instructions;
        this.enrollments = enrollments;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) return;

        users.save(User.builder().id("u1").name("Ada Admin")
            .email("ada@acme.test").isAdmin(true).build());
        users.save(User.builder().id("u2").name("Chris Checker")
            .email("chris@acme.test").isAdmin(false).build());
        users.save(User.builder().id("u3").name("Eshan Maker")
            .email("eshan@acme.test").isAdmin(false).build());
        users.save(User.builder().id("u4").name("Rita Reader")
            .email("rita@acme.test").isAdmin(false).build());

        Persona support = personas.save(Persona.builder()
            .name("Customer Support Assistant")
            .description("Helps support agents draft responses.")
            .createdBy("u1").build());

        Persona finops = personas.save(Persona.builder()
            .name("FinOps Reviewer")
            .description("Reviews cloud spend variances.")
            .createdBy("u1").build());

        instructions.save(Instruction.builder()
            .personaId(support.getId())
            .name("Tone").description("Be friendly and concise.").build());
        instructions.save(Instruction.builder()
            .personaId(support.getId())
            .name("Escalation").description("Escalate billing issues to tier-2.").build());
        instructions.save(Instruction.builder()
            .personaId(finops.getId())
            .name("Threshold").description("Flag any month-over-month delta above 15%.").build());

        // Pre-seed enrollments to mirror UI bootstrap
        enrollments.save(PersonaEnrollment.builder()
            .userId("u2").personaId(support.getId())
            .role(PersonaRole.CHECKER).grantedBy("u1").build());
        enrollments.save(PersonaEnrollment.builder()
            .userId("u3").personaId(support.getId())
            .role(PersonaRole.MAKER).grantedBy("u1").build());
        enrollments.save(PersonaEnrollment.builder()
            .userId("u4").personaId(support.getId())
            .role(PersonaRole.READER).grantedBy("u1").build());
        enrollments.save(PersonaEnrollment.builder()
            .userId("u2").personaId(finops.getId())
            .role(PersonaRole.CHECKER).grantedBy("u1").build());
    }
}
