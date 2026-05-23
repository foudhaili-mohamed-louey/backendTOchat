package com.st2i.projectsmicroservice.specification.role;

import com.st2i.projectsmicroservice.dto.role.ProjectRoleSearchCriteriaDTO;
import com.st2i.projectsmicroservice.entity.role.ProjectRole;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProjectRoleSpecification {

    private ProjectRoleSpecification() {
    }

    public static Specification<ProjectRole> withCriteria(ProjectRoleSearchCriteriaDTO criteria) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (criteria == null) {
                predicates.add(cb.isTrue(root.get("active")));
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            // ACTIVE
            if (criteria.getActive() != null) {
                predicates.add(
                        cb.equal(root.get("active"), criteria.getActive())
                );
            } else {
                predicates.add(
                        cb.isTrue(root.get("active"))
                );
            }

            // KEYWORD
            if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {

                String keyword = "%" + criteria.getKeyword().trim().toLowerCase() + "%";

                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), keyword),
                                cb.like(cb.lower(root.get("description")), keyword)
                        )
                );
            }

            // UNIQUE ROLE
            if (criteria.getUniqueRole() != null) {
                predicates.add(
                        cb.equal(root.get("uniqueRole"), criteria.getUniqueRole())
                );
            }

            // ROLE CATEGORY
            if (criteria.getRoleCategoryId() != null) {
                predicates.add(
                        cb.equal(root.get("roleCategory").get("id"), criteria.getRoleCategoryId())
                );
            }

            // HIERARCHY LEVEL
            if (criteria.getHierarchyLevel() != null) {
                predicates.add(
                        cb.equal(root.get("hierarchyLevel"), criteria.getHierarchyLevel())
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}