package com.st2i.usersrolesmicroservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "role_permissions",
        uniqueConstraints = {
                // prevent assigning same permission twice to same role
                @UniqueConstraint(columnNames = {"role_metadata_id", "permission_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RolePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // replaced roleName string FK with proper JPA relationship
    @ManyToOne
    @JoinColumn(name = "role_metadata_id", nullable = false)
    private RoleMetadata roleMetadata;

    @ManyToOne
    @JoinColumn(name = "permission_id", nullable = false)
    private Permission permission;
}
