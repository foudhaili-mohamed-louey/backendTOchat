package com.st2i.projectsmicroservice.repository.team;

import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import com.st2i.projectsmicroservice.entity.team.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeamId(Long teamId);

    Optional<TeamMember> findByTeamIdAndUserId(Long teamId, String userId);

    boolean existsByTeamIdAndUserId(Long teamId, String userId);

    boolean existsByProjectRoleId(Long projectRoleId);

    @Query("""
           select count(tm) > 0
           from TeamMember tm
           join tm.team t
           join t.project p
           where tm.projectRole.id = :projectRoleId
           and p.status in :statuses
           """)
    boolean existsRoleInActiveProjects(
            @Param("projectRoleId") Long projectRoleId,
            @Param("statuses") Collection<ProjectStatus> statuses
    );
}