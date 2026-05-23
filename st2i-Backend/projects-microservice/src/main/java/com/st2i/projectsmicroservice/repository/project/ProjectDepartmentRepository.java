package com.st2i.projectsmicroservice.repository.project;

import com.st2i.projectsmicroservice.entity.project.ProjectDepartment;
import com.st2i.projectsmicroservice.entity.project.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProjectDepartmentRepository extends JpaRepository<ProjectDepartment, Long> {

    boolean existsByProjectIdAndDepartmentId(Long projectId, Long departmentId);

    List<ProjectDepartment> findByProjectId(Long projectId);

    void deleteByProjectIdAndDepartmentId(Long projectId, Long departmentId);

    @Query("""
            SELECT COUNT(pd) > 0
            FROM ProjectDepartment pd
            JOIN pd.project p
            WHERE pd.departmentId = :departmentId
              AND p.active = true
              AND p.status IN :blockingStatuses
            """)
    boolean existsBlockingProjectForDepartment(
            @Param("departmentId") Long departmentId,
            @Param("blockingStatuses") Collection<ProjectStatus> blockingStatuses
    );
}