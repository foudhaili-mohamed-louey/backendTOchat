package com.st2i.usersrolesmicroservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
        name = "role_metadata",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "keycloak_role_id"),
                @UniqueConstraint(columnNames = "name")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "keycloak_role_id", nullable = false, unique = true, length = 36)
    @NotBlank(message = "Keycloak role ID is required")
    private String keycloakRoleId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Role name is required")
    private String name;

    @Column(name = "level", nullable = false)
    @NotNull(message = "Level is required")
    @Min(value = 0, message = "Level must be at least 0")
    @Max(value = 100, message = "Level must be at most 100")
    private Integer level;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // true for SUPER_ADMIN and ADMIN — cannot be deleted or modified
    @Column(name = "is_system_role", nullable = false)
    @Builder.Default
    private Boolean isSystemRole = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // one role → many role_permissions (RBAC)
    @JsonIgnore
    @OneToMany(mappedBy = "roleMetadata", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RolePermission> rolePermissions;

    // one role → many users (UserMapper relation)
    // NO cascade here — deleting a role must NOT delete users
    // NO orphanRemoval — same reason
    // LAZY — never load all users when fetching a role
    @JsonIgnore
    @OneToMany(mappedBy = "roleMetadata", fetch = FetchType.LAZY)
    private List<UserMapperEntity> users;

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