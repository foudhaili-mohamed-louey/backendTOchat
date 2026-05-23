package com.st2i.projectsmicroservice.specification.team;

import com.st2i.projectsmicroservice.dto.team.TeamSearchCriteriaDTO;
import com.st2i.projectsmicroservice.entity.team.Team;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TeamSpecification {

    private TeamSpecification() {
    }

    public static Specification<Team> withCriteria(TeamSearchCriteriaDTO criteria) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // ONLY ACTIVE TEAMS
            predicates.add(cb.isTrue(root.get("active")));

            if (criteria == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            // KEYWORD SEARCH
            if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {

                String keyword = "%" + criteria.getKeyword().trim().toLowerCase() + "%";

                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), keyword),
                                cb.like(cb.lower(root.get("description")), keyword)
                        )
                );
            }

            // STATUS
            if (criteria.getStatus() != null) {
                predicates.add(
                        cb.equal(root.get("status"), criteria.getStatus())
                );
            }

            // PROJECT
            if (criteria.getProjectId() != null) {
                predicates.add(
                        cb.equal(root.get("project").get("id"), criteria.getProjectId())
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}