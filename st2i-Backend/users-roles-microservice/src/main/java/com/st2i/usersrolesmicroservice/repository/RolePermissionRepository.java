package com.st2i.usersrolesmicroservice.repository;

import com.st2i.usersrolesmicroservice.entity.Permission;
import com.st2i.usersrolesmicroservice.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {

    List<RolePermission> findByRoleMetadataId(Long roleMetadataId);

    List<RolePermission> findByPermissionId(Long permissionId);

    Optional<RolePermission> findByRoleMetadataIdAndPermissionId(Long roleMetadataId, Long permissionId);

    boolean existsByRoleMetadataIdAndPermissionId(Long roleMetadataId, Long permissionId);
    @Modifying
    @Transactional
    void deleteByRoleMetadataId(Long roleMetadataId);
}