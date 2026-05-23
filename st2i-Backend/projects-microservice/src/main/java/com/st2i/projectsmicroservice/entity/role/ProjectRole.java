package com.st2i.projectsmicroservice.entity.role;

import com.st2i.projectsmicroservice.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "project_roles")
public class ProjectRole extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Boolean active = true;

    private Boolean uniqueRole;

    @Column(nullable = false)
    private Integer hierarchyLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_category_id")
    private RoleCategory roleCategory;

    @PrePersist
    public void prePersist() {
        if (active == null) {
            active = true;
        }

        if (uniqueRole == null) {
            uniqueRole = false;
        }

        if (hierarchyLevel == null) {
            hierarchyLevel = 5;
        }
    }
}