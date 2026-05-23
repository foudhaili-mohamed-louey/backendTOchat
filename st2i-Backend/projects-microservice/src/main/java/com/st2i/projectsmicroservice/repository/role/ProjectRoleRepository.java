package com.st2i.projectsmicroservice.repository.role;

import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProjectRoleRepository extends JpaRepository<ProjectRole, Long>, JpaSpecificationExecutor<ProjectRole> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndActiveTrue(String name);

    boolean existsByRoleCategoryId(Long roleCategoryId);
    boolean existsByRoleCategoryIdAndActiveTrue(Long roleCategoryId);
}