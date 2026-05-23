package com.st2i.usersrolesmicroservice.repository;

import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleMetadataRepository extends JpaRepository<RoleMetadata, Long> , JpaSpecificationExecutor<RoleMetadata> {

    // ===== FIND =====
    Optional<RoleMetadata> findByKeycloakRoleId(String keycloakRoleId);
    Optional<RoleMetadata> findByName(String name);

    // ===== EXISTS =====
    boolean existsByKeycloakRoleId(String keycloakRoleId);
    boolean existsByName(String name);

    // ===== SYSTEM ROLE =====
    boolean existsByNameAndIsSystemRoleTrue(String name);
    boolean existsByIdAndIsSystemRoleTrue(Long id);
    List<RoleMetadata> findByIsSystemRoleTrue();

    // ===== LEVEL =====
    List<RoleMetadata> findByLevelLessThan(Integer level);

    // ===== SYSTEM INTEGRITY =====
    // count system roles — ensures at least one always remains
    @Query("SELECT COUNT(r) FROM RoleMetadata r WHERE r.isSystemRole = true")
    long countSystemRoles();
}