package com.st2i.usersrolesmicroservice.specification;

import com.st2i.usersrolesmicroservice.DTO.roleDTO.RoleSearchCriteria;
import com.st2i.usersrolesmicroservice.entity.RoleMetadata;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RoleMetadataSpecification {

    public static Specification<RoleMetadata> withFilters(RoleSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // NAME — partial, case-insensitive
            if (hasText(criteria.getName())) {
                predicates.add(cb.like(
                        cb.lower(root.get("name")),
                        "%" + criteria.getName().toLowerCase() + "%"
                ));
            }

            // BOOLEAN DROPDOWN
            if (criteria.getIsSystemRole() != null) {
                predicates.add(cb.equal(
                        root.get("isSystemRole"),
                        criteria.getIsSystemRole()
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}