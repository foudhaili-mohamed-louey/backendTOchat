package com.st2i.projectsmicroservice.specification.role;

import com.st2i.projectsmicroservice.dto.role.RoleCategorySearchCriteriaDTO;
import com.st2i.projectsmicroservice.entity.role.RoleCategory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RoleCategorySpecification {

    private RoleCategorySpecification() {
    }

    public static Specification<RoleCategory> withCriteria(RoleCategorySearchCriteriaDTO criteria) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (criteria == null) {
                predicates.add(cb.isTrue(root.get("active")));
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            if (criteria.getActive() != null) {
                predicates.add(cb.equal(root.get("active"), criteria.getActive()));
            } else {
                predicates.add(cb.isTrue(root.get("active")));
            }

            if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {
                String keyword = "%" + criteria.getKeyword().trim().toLowerCase() + "%";

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), keyword),
                        cb.like(cb.lower(root.get("description")), keyword),
                        cb.like(cb.lower(root.get("color")), keyword)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}