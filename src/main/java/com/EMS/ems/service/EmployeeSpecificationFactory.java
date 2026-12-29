package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Builds persistence queries for the employee directory filters. */
@Component
public class EmployeeSpecificationFactory {

    public Specification<Employee> create(EmployeeSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.id() != null) {
                predicates.add(cb.equal(root.get("id"), criteria.id()));
            }
            addContainsFilter(predicates, root, cb, "username", criteria.username());
            addContainsFilter(predicates, root, cb, "firstName", criteria.firstName());
            addContainsFilter(predicates, root, cb, "lastName", criteria.lastName());
            addContainsFilter(predicates, root, cb, "email", criteria.email());
            addContainsFilter(predicates, root, cb, "phone", criteria.phone());

            if (criteria.role() != null) {
                predicates.add(cb.equal(root.get("role"), criteria.role()));
            }
            if (criteria.enabled() != null) {
                predicates.add(cb.equal(root.get("enabled"), criteria.enabled()));
            }
            if (criteria.dateOfBirth() != null) {
                predicates.add(cb.equal(root.get("dateOfBirth"), criteria.dateOfBirth()));
            }
            if (criteria.birthYear() != null) {
                LocalDate yearStart = LocalDate.of(criteria.birthYear(), 1, 1);
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateOfBirth"), yearStart));
                predicates.add(cb.lessThan(root.get("dateOfBirth"), yearStart.plusYears(1)));
            }
            if (criteria.dobFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateOfBirth"), criteria.dobFrom()));
            }
            if (criteria.dobTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateOfBirth"), criteria.dobTo()));
            }

            String keyword = normalize(criteria.keyword());
            if (keyword != null) {
                String pattern = "%" + escapeLike(keyword) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), pattern, '\\'),
                        cb.like(cb.lower(root.get("firstName")), pattern, '\\'),
                        cb.like(cb.lower(root.get("lastName")), pattern, '\\'),
                        cb.like(cb.lower(root.get("email")), pattern, '\\'),
                        cb.like(cb.lower(root.get("phone")), pattern, '\\')
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void addContainsFilter(
            List<Predicate> predicates,
            jakarta.persistence.criteria.Root<Employee> root,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            String field,
            String value
    ) {
        String normalized = normalize(value);
        if (normalized != null) {
            predicates.add(cb.like(
                    cb.lower(root.get(field)),
                    "%" + escapeLike(normalized) + "%",
                    '\\'
            ));
        }
    }

    private static String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
