package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    Page<OrderDto> findAll(Pageable pageable);

    Page<OrderDto> findAll(Long clientId, Long employeeId, Boolean approved, Pageable pageable);

    Page<OrderDto> findAll(String keyword, Long clientId, Long employeeId, Boolean approved, Pageable pageable);

    Page<OrderDto> findByClientId(Long clientId, Pageable pageable);

    Page<OrderDto> findByEmployeeId(Long employeeId, Pageable pageable);

    OrderDto findById(Long id);

    OrderDto create(OrderDto dto);

    OrderDto addOrUpdateRow(Long orderId, OrderRowDto rowDto);

    OrderDto updateRowQuantity(Long orderId, Long rowId, Long quantity);

    OrderDto removeRow(Long orderId, Long rowId);

    OrderDto assignEmployee(Long orderId, Long employeeId);

    OrderDto approve(Long orderId, Long employeeId);

    OrderDto unapprove(Long orderId);

    void deleteById(Long id);
}
