package com.epam.rd.autocode.assessment.appliances.specification;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OrderSpecification {

    private OrderSpecification() {
    }

    public static Specification<Orders> withFilters(Long clientId, Long employeeId, Boolean approved) {
        return withFilters(null, clientId, employeeId, approved);
    }

    public static Specification<Orders> withFilters(String keyword, Long clientId, Long employeeId, Boolean approved) {
        return Specification.where(hasKeyword(keyword))
                .and(hasClientId(clientId))
                .and(hasEmployeeId(employeeId))
                .and(hasApproved(approved));
    }

    public static Specification<Orders> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String trimmed = keyword.trim();
        String pattern = "%" + trimmed.toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            Join<Object, Object> clientJoin = root.join("client", JoinType.LEFT);
            Join<Object, Object> employeeJoin = root.join("employee", JoinType.LEFT);
            Join<Object, Object> rowJoin = root.join("orderRowSet", JoinType.LEFT);
            Join<Object, Object> applianceJoin = rowJoin.join("appliance", JoinType.LEFT);

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(cb.coalesce(clientJoin.get("name"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(clientJoin.get("email"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(employeeJoin.get("name"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(employeeJoin.get("email"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(applianceJoin.get("name"), "")), pattern));
            predicates.add(cb.like(cb.lower(cb.coalesce(applianceJoin.get("model"), "")), pattern));

            try {
                Long id = Long.valueOf(trimmed);
                predicates.add(cb.equal(root.get("id"), id));
            } catch (NumberFormatException ignored) {
            }

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Orders> hasClientId(Long clientId) {
        if (clientId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.join("client", JoinType.INNER).get("id"), clientId);
    }

    public static Specification<Orders> hasEmployeeId(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.join("employee", JoinType.INNER).get("id"), employeeId);
    }

    public static Specification<Orders> hasApproved(Boolean approved) {
        if (approved == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("approved"), approved);
    }
}
