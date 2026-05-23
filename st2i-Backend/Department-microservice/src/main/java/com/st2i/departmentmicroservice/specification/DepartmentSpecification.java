package com.st2i.departmentmicroservice.specification;

import com.st2i.departmentmicroservice.dto.Department.DepartmentSearchCriteria;
import com.st2i.departmentmicroservice.entity.Department;
import com.st2i.departmentmicroservice.entity.DepartmentType;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class DepartmentSpecification implements Specification<Department> {

    private final DepartmentSearchCriteria criteria;

    public DepartmentSpecification(DepartmentSearchCriteria criteria) {
        this.criteria = criteria;
    }

    @Override
    public Predicate toPredicate(Root<Department> root,
                                 CriteriaQuery<?> query,
                                 CriteriaBuilder cb) {

        List<Predicate> predicates = new ArrayList<>();

        if (criteria == null) {
            return cb.conjunction();
        }

        if (criteria.getName() != null && !criteria.getName().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(root.get("name")),
                    "%" + criteria.getName().toLowerCase() + "%"
            ));
        }

        if (criteria.getCode() != null && !criteria.getCode().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(root.get("code")),
                    "%" + criteria.getCode().toLowerCase() + "%"
            ));
        }

        // FIXED: entity field is "location", not "localisation"
        if (criteria.getLocalisation() != null && !criteria.getLocalisation().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(root.get("location")),
                    "%" + criteria.getLocalisation().toLowerCase() + "%"
            ));
        }

        // FIXED: entity field is "active", not "isActive"
        if (criteria.getIsActive() != null) {
            predicates.add(cb.equal(
                    root.get("active"),
                    criteria.getIsActive()
            ));
        }

        if (criteria.getType() != null && !criteria.getType().isBlank()) {
            try {
                DepartmentType type = DepartmentType.valueOf(criteria.getType().toUpperCase());
                predicates.add(cb.equal(root.get("type"), type));
            } catch (IllegalArgumentException e) {
                predicates.add(cb.disjunction());
            }
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}