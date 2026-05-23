package com.st2i.projectsmicroservice.entity.team;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.st2i.projectsmicroservice.entity.BaseEntity;
import com.st2i.projectsmicroservice.entity.project.Project;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "teams")
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private TeamStatus status =  TeamStatus.FREE;

    @Column(nullable = false)
    private Boolean active = true;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", unique = true)
    private Project project;

    @Builder.Default
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TeamMember> members = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = TeamStatus.FREE;
        }

        if (active == null) {
            active = true;
        }
    }
}