package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    @EntityGraph(attributePaths = {
            "client",
            "employee",
            "orderRowSet",
            "orderRowSet.appliance",
            "orderRowSet.appliance.manufacturer"
    })
    Optional<Orders> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"client", "employee"})
    Page<Orders> findByClientIdOrderByIdDesc(Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee"})
    Page<Orders> findByEmployeeIdOrderByIdDesc(Long employeeId, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee"})
    Page<Orders> findByApprovedOrderByIdDesc(Boolean approved, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "employee"})
    Page<Orders> findAllByOrderByIdDesc(Pageable pageable);

    List<Orders> findByClientId(Long clientId);
}