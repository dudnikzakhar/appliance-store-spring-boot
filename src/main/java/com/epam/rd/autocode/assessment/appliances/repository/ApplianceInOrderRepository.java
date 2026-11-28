package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplianceInOrderRepository extends JpaRepository<OrderRow, Long> {

    @EntityGraph(attributePaths = {"appliance", "appliance.manufacturer"})
    List<OrderRow> findAllByOrderByAmountAsc();

    @EntityGraph(attributePaths = {"appliance", "appliance.manufacturer"})
    List<OrderRow> findAllByOrderByAmountDesc();

    @EntityGraph(attributePaths = {"appliance", "appliance.manufacturer"})
    List<OrderRow> findByApplianceNameContainingIgnoreCase(String applianceName);

    boolean existsByApplianceId(Long applianceId);
}