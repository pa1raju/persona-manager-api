package com.acme.personamanager.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "USERS")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Column(name = "EMAIL", nullable = false, length = 200)
    private String email;

    @Column(name = "IS_ADMIN", nullable = false)
    private boolean isAdmin;
}
