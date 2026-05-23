package com.st2i.projectsmicroservice.repository.team;

import com.st2i.projectsmicroservice.entity.team.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long>, JpaSpecificationExecutor<Team> {

    Optional<Team> findByProjectId(Long projectId);

    boolean existsByProjectId(Long projectId);

    boolean existsByNameIgnoreCaseAndActiveTrue(String name);

    boolean existsByNameIgnoreCaseAndActiveTrueAndIdNot(String name, Long id);

    List<Team> findByActiveTrue();

    Optional<Team> findByIdAndActiveTrue(Long id);
}