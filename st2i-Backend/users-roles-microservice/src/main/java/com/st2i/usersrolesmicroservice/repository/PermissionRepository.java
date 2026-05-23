package com.st2i.usersrolesmicroservice.repository;

import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.PermissionAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    List<Permission> findByModuleId(Long moduleId);

    List<Permission> findByAction(PermissionAction action);

    Optional<Permission> findByModuleIdAndAction(Long moduleId, PermissionAction action);

}