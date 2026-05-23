package com.st2i.usersrolesmicroservice.specification;

import com.st2i.usersrolesmicroservice.DTO.userDTO.UserSearchCriteria;
import com.st2i.usersrolesmicroservice.entity.UserMapperEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserMapperSpecification {

    public static Specification<UserMapperEntity> withFilters(UserSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            if (hasText(criteria.getUsername())) {
                predicates.add(cb.like(
                        cb.lower(root.get("username")),
                        "%" + criteria.getUsername().toLowerCase() + "%"
                ));
            }

            if (hasText(criteria.getFirstName())) {
                predicates.add(cb.like(
                        cb.lower(root.get("firstName")),
                        "%" + criteria.getFirstName().toLowerCase() + "%"
                ));
            }

            if (hasText(criteria.getLastName())) {
                predicates.add(cb.like(
                        cb.lower(root.get("lastName")),
                        "%" + criteria.getLastName().toLowerCase() + "%"
                ));
            }

            if (hasText(criteria.getProfession())) {
                predicates.add(cb.like(
                        cb.lower(root.get("profession")),
                        "%" + criteria.getProfession().toLowerCase() + "%"
                ));
            }

            if (hasText(criteria.getCin())) {
                predicates.add(cb.equal(root.get("cin"), criteria.getCin()));
            }

            if (hasText(criteria.getSex())) {
                predicates.add(cb.equal(
                        cb.lower(root.get("sex")),
                        criteria.getSex().toLowerCase()
                ));
            }

            if (criteria.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), criteria.getIsActive()));
            }

            if (criteria.getEmailVerified() != null) {
                predicates.add(cb.equal(root.get("emailVerified"), criteria.getEmailVerified()));
            }

            if (criteria.getRoleMetadataId() != null) {
                predicates.add(cb.equal(
                        root.get("roleMetadata").get("id"),
                        criteria.getRoleMetadataId()
                ));
            }

            if (criteria.getDepartmentId() != null) {
                predicates.add(cb.equal(root.get("departmentId"), criteria.getDepartmentId()));
            }

            if (criteria.getDepartmentIds() != null && !criteria.getDepartmentIds().isEmpty()) {
                predicates.add(root.get("departmentId").in(criteria.getDepartmentIds()));
            }

            if (criteria.getHireDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("hireDate"),
                        criteria.getHireDateFrom()
                ));
            }

            if (criteria.getHireDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("hireDate"),
                        criteria.getHireDateTo()
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}