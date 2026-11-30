package com.epam.rd.autocode.assessment.appliances.specification;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EmployeeSpecification {

    private EmployeeSpecification() {
    }

    public static Specification<Employee> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String trimmed = keyword.trim();
        String pattern = "%" + trimmed.toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(cb.coalesce(root.get("name"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(root.get("email"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(root.get("department"), "")), pattern));

            try {
                Long id = Long.valueOf(trimmed);
                predicates.add(cb.equal(root.get("id"), id));
            } catch (NumberFormatException ignored) {
            }

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
