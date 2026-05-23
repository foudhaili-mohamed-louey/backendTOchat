package com.st2i.projectsmicroservice.repository.role;

import com.st2i.projectsmicroservice.entity.role.RoleCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoleCategoryRepository extends JpaRepository<RoleCategory, Long>, JpaSpecificationExecutor<RoleCategory> {

}