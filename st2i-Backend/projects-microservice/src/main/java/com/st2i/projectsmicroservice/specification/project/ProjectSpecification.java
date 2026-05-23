package com.st2i.projectsmicroservice.specification.project;

import com.st2i.projectsmicroservice.dto.project.ProjectSearchCriteriaDTO;
import com.st2i.projectsmicroservice.entity.project.Project;
import com.st2i.projectsmicroservice.entity.team.Team;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProjectSpecification {

    private ProjectSpecification() {
    }

    public static Specification<Project> withCriteria(ProjectSearchCriteriaDTO criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("active")));

            if (criteria == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {
                String keyword = "%" + criteria.getKeyword().toLowerCase() + "%";

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), keyword),
                        cb.like(cb.lower(root.get("description")), keyword),
                        cb.like(cb.lower(root.get("clientName")), keyword)
                ));
            }

            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }

            if (criteria.getClientName() != null && !criteria.getClientName().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("clientName")),
                        "%" + criteria.getClientName().toLowerCase() + "%"
                ));
            }

            if (criteria.getTeamId() != null) {
                Join<Project, Team> teamJoin = root.join("team", JoinType.INNER);
                predicates.add(cb.equal(teamJoin.get("id"), criteria.getTeamId()));
            }

            if (criteria.getStartDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("startDate"),
                        criteria.getStartDateFrom()
                ));
            }

            if (criteria.getEndDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("endDate"),
                        criteria.getEndDateTo()
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}