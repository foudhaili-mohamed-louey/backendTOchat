package com.st2i.traceabilitymicroservice.repository;

import com.st2i.traceabilitymicroservice.entity.TraceLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TraceLogRepository extends JpaRepository<TraceLog, Long>,
        JpaSpecificationExecutor<TraceLog> {

    // ===== ARCHIVE =====
    List<TraceLog> findByTimestampBefore(LocalDateTime dateTime);
    void deleteByTimestampBefore(LocalDateTime dateTime);

    // ===== STATS =====
    @Query("SELECT COUNT(t) FROM TraceLog t WHERE t.timestamp >= :from")
    long countSince(@Param("from") LocalDateTime from);


}
