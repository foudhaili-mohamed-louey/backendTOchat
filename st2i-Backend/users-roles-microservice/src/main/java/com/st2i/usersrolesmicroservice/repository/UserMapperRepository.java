package com.st2i.usersrolesmicroservice.repository;

import com.st2i.usersrolesmicroservice.entity.UserMapperEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMapperRepository extends JpaRepository<UserMapperEntity, Long>,
        JpaSpecificationExecutor<UserMapperEntity> {

    // ── UNIQUE LOOKUPS ───────────────────────────────────────────
    Optional<UserMapperEntity> findByKeycloakId(String keycloakId);
    Optional<UserMapperEntity> findByUsername(String username);
    Optional<UserMapperEntity> findByEmail(String email);
    Optional<UserMapperEntity> findByCin(String cin);

    // ── EXISTS CHECKS ────────────────────────────────────────────
    boolean existsByKeycloakId(String keycloakId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByCin(String cin);

    // ── BUSINESS CHECKS ──────────────────────────────────────────
    List<UserMapperEntity> findByRoleMetadataId(Long roleMetadataId);
    boolean existsByRoleMetadataId(Long roleMetadataId);
    List<UserMapperEntity> findByDepartmentId(Long departmentId);

    List<UserMapperEntity> findAllByKeycloakIdIn(List<String> keycloakIds);

    // ── DISTINCT PROFESSIONS ─────────────────────────────────────
    @Query("""
           SELECT DISTINCT u.profession
           FROM UserMapperEntity u
           WHERE u.profession IS NOT NULL
             AND TRIM(u.profession) <> ''
           ORDER BY u.profession ASC
           """)
    List<String> findDistinctProfessions();
}