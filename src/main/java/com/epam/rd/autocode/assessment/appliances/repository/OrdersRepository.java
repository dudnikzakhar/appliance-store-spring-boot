package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository<Orders, Long>, JpaSpecificationExecutor<Orders> {

    @EntityGraph(attributePaths = {
            "client",
            "employee",
            "orderRowSet",
            "orderRowSet.appliance"
    })
    @Override
    Page<Orders> findAll(Specification<Orders> spec, Pageable pageable);

    @EntityGraph(attributePaths = {
            "client",
            "employee",
            "orderRowSet",
            "orderRowSet.appliance",
            "orderRowSet.appliance.manufacturer"
    })
    Optional<Orders> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"client", "employee", "orderRowSet", "orderRowSet.appliance"})
    Page<Orders> findByClientIdOrderByIdDesc(Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee", "orderRowSet", "orderRowSet.appliance"})
    Page<Orders> findByEmployeeIdOrderByIdDesc(Long employeeId, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee", "orderRowSet", "orderRowSet.appliance"})
    Page<Orders> findByApprovedOrderByIdDesc(Boolean approved, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee", "orderRowSet", "orderRowSet.appliance"})
    Page<Orders> findAllByOrderByIdDesc(Pageable pageable);

    List<Orders> findByClientId(Long clientId);

    boolean existsByClientId(Long clientId);

    boolean existsByEmployeeId(Long employeeId);
}