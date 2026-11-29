package com.epam.rd.autocode.assessment.appliances.specification;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.jpa.domain.Specification;

public final class OrderSpecification {

    private OrderSpecification() {
    }

    public static Specification<Orders> withFilters(Long clientId, Long employeeId, Boolean approved) {
        return Specification.where(hasClientId(clientId))
                .and(hasEmployeeId(employeeId))
                .and(hasApproved(approved));
    }

    public static Specification<Orders> hasClientId(Long clientId) {
        if (clientId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("client").get("id"), clientId);
    }

    public static Specification<Orders> hasEmployeeId(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("employee").get("id"), employeeId);
    }

    public static Specification<Orders> hasApproved(Boolean approved) {
        if (approved == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("approved"), approved);
    }
}
