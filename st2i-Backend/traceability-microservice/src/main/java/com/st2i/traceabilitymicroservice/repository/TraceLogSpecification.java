package com.st2i.traceabilitymicroservice.repository;

import com.st2i.traceabilitymicroservice.entity.TraceLog;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TraceLogSpecification {

    public static Specification<TraceLog> search(
            String username,
            String service,
            String method,
            String endpoint,
            String ipAddress,
            Integer statusCode,
            LocalDateTime from,
            LocalDateTime to
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (username != null && !username.isBlank())
                predicates.add(cb.like(cb.lower(root.get("username")),
                        "%" + username.toLowerCase() + "%"));

            if (service != null && !service.isBlank())
                predicates.add(cb.like(cb.lower(root.get("serviceName")),
                        "%" + service.toLowerCase() + "%"));

            if (method != null && !method.isBlank())
                predicates.add(cb.like(cb.lower(root.get("method")),
                        "%" + method.toLowerCase() + "%"));

            if (endpoint != null && !endpoint.isBlank())
                predicates.add(cb.like(cb.lower(root.get("endpoint")),
                        "%" + endpoint.toLowerCase() + "%"));

            if (ipAddress != null && !ipAddress.isBlank())
                predicates.add(cb.equal(root.get("ipAddress"), ipAddress));

            if (statusCode != null)
                predicates.add(cb.equal(root.get("statusCode"), statusCode));

            if (from != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from));

            if (to != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), to));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

