package com.st2i.usersrolesmicroservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_mapper",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "keycloak_id"),
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email"),
                @UniqueConstraint(columnNames = "cin")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMapperEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ===== KEYCLOAK MIRROR FIELDS =====
    @Column(name = "keycloak_id", nullable = false, unique = true, length = 36)
    private String keycloakId;

    @Column(name = "username", nullable = false, unique = true, length = 255)
    private String username;

    @Column(name = "first_name", length = 255)
    private String firstName;

    @Column(name = "last_name", length = 255)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // ===== CUSTOM ATTRIBUTES (mirrored from Keycloak attributes) =====
    @Column(name = "cin", unique = true, length = 8)
    private String cin;

    @Column(name = "phone", length = 8)
    private String phone;

    @Column(name = "photo_url", columnDefinition = "TEXT")
    private String photoUrl;

    @Column(name = "sex", length = 10)
    private String sex;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "profession", length = 30)
    private String profession;

    // ===== RELATION FIELDS (FK bridges to other PostgreSQL tables) =====

    // Role — FK to role_metadata (local PostgreSQL — NOT Keycloak role)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_metadata_id")
    private RoleMetadata roleMetadata;

    // Department — ID only (department lives in department-microservice)
    // We store only the ID — no JPA join across microservices
    @Column(name = "department_id")
    private Long departmentId;

    // ===== TIMESTAMPS =====
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}