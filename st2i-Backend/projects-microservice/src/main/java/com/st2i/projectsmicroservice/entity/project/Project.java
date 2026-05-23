package com.st2i.projectsmicroservice.entity.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.st2i.projectsmicroservice.entity.BaseEntity;
import com.st2i.projectsmicroservice.entity.team.Team;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "projects")
public class Project extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal budget;

    private String clientName;

    @Column(nullable = false)
    private Boolean active = true;

    @JsonIgnore
    @OneToOne(mappedBy = "project")
    private Team team;

    @Builder.Default
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectDepartment> departments = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = ProjectStatus.DRAFT;
        }

        if (active == null) {
            active = true;
        }
    }
}