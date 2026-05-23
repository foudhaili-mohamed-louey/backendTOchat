package com.st2i.projectsmicroservice.repository.project;

import com.st2i.projectsmicroservice.entity.project.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    @EntityGraph(attributePaths = {"team", "departments"})
    Optional<Project> findWithTeamAndDepartmentsByIdAndActiveTrue(Long id);
}