package com.acme.personamanager.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "INSTRUCTIONS")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Instruction {
    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "PERSONA_ID", nullable = false, length = 64)
    private String personaId;

    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Column(name = "DESCRIPTION", length = 4000)
    private String description;

    @Column(name = "VERSION_NO", nullable = false)
    private int version;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        if (updatedAt == null) updatedAt = Instant.now();
        if (version == 0) version = 1;
    }
}
