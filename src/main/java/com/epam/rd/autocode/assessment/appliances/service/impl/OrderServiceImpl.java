package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import com.epam.rd.autocode.assessment.appliances.specification.OrderSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;

    @Override
    public Page<OrderDto> findAll(Pageable pageable) {
        return ordersRepository.findAllByOrderByIdDesc(pageable)
                .map(order -> modelMapper.map(order, OrderDto.class));
    }

    @Override
    public Page<OrderDto> findAll(Long clientId, Long employeeId, Boolean approved, Pageable pageable) {
        return findAll(null, clientId, employeeId, approved, pageable);
    }

    @Override
    public Page<OrderDto> findAll(String keyword, Long clientId, Long employeeId, Boolean approved, Pageable pageable) {
        return ordersRepository.findAll(OrderSpecification.withFilters(keyword, clientId, employeeId, approved), pageable)
                .map(order -> modelMapper.map(order, OrderDto.class));
    }

    @Override
    public Page<OrderDto> findByClientId(Long clientId, Pageable pageable) {
        return ordersRepository.findByClientIdOrderByIdDesc(clientId, pageable)
                .map(order -> modelMapper.map(order, OrderDto.class));
    }

    @Override
    public Page<OrderDto> findByEmployeeId(Long employeeId, Pageable pageable) {
        return ordersRepository.findByEmployeeIdOrderByIdDesc(employeeId, pageable)
                .map(order -> modelMapper.map(order, OrderDto.class));
    }

    @Override
    public OrderDto findById(Long id) {
        Orders order = getOrderWithDetailsOrThrow(id);
        return modelMapper.map(order, OrderDto.class);
    }

    @Override
    @Transactional
    public OrderDto create(OrderDto dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        Employee employee = null;
        if (dto.getEmployeeId() != null) {
            employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));
        }

        Orders order = Orders.builder()
                .client(client)
                .employee(employee)
                .approved(false)
                .build();

        if (dto.getOrderRows() != null) {
            for (OrderRowDto rowDto : dto.getOrderRows()) {
                Appliance appliance = getApplianceOrThrow(rowDto.getApplianceId());
                OrderRow row = OrderRow.builder()
                        .appliance(appliance)
                        .number(rowDto.getNumber())
                        .build();
                row.recalculateAmount();
                order.getOrderRowSet().add(row);
            }
        }

        Orders saved = ordersRepository.save(order);
        log.info("Created order id={} for clientId={}", saved.getId(), client.getId());
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    public OrderDto addOrUpdateRow(Long orderId, OrderRowDto rowDto) {
        Orders order = getOrderWithDetailsOrThrow(orderId);
        ensureOrderIsModifiable(order);

        Appliance appliance = getApplianceOrThrow(rowDto.getApplianceId());

        Optional<OrderRow> existingRow = order.getOrderRowSet().stream()
                .filter(row -> row.getAppliance() != null && Objects.equals(row.getAppliance().getId(), appliance.getId()))
                .findFirst();

        if (existingRow.isPresent()) {
            existingRow.get().changeQuantity(rowDto.getNumber());
        } else {
            OrderRow newRow = OrderRow.builder()
                    .appliance(appliance)
                    .number(rowDto.getNumber())
                    .build();
            newRow.recalculateAmount();
            order.getOrderRowSet().add(newRow);
        }

        Orders saved = ordersRepository.save(order);
        log.info("Updated order id={} with applianceId={} quantity={}", orderId, appliance.getId(), rowDto.getNumber());
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public OrderDto updateRowQuantity(Long orderId, Long rowId, Long quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessRuleException("Quantity must be a positive number");
        }
        Orders order = getOrderWithDetailsOrThrow(orderId);
        ensureOrderIsModifiable(order);

        OrderRow row = order.getOrderRowSet().stream()
                .filter(r -> Objects.equals(r.getId(), rowId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("OrderRow id=" + rowId + " not found in order id=" + orderId));

        row.changeQuantity(quantity);
        Orders saved = ordersRepository.save(order);
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    public OrderDto removeRow(Long orderId, Long rowId) {
        Orders order = getOrderWithDetailsOrThrow(orderId);
        ensureOrderIsModifiable(order);

        boolean removed = order.getOrderRowSet().removeIf(row -> Objects.equals(row.getId(), rowId));
        if (!removed) {
            throw new ResourceNotFoundException("OrderRow id=" + rowId + " not found in order id=" + orderId);
        }

        Orders saved = ordersRepository.save(order);
        log.info("Removed row id={} from order id={}", rowId, orderId);
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public OrderDto assignEmployee(Long orderId, Long employeeId) {
        if (employeeId == null) {
            throw new BusinessRuleException("Employee must be selected to assign to order id=" + orderId);
        }
        Orders order = getOrderWithDetailsOrThrow(orderId);
        ensureOrderIsModifiable(order);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        order.setEmployee(employee);
        Orders saved = ordersRepository.save(order);
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public OrderDto approve(Long orderId, Long employeeId) {
        Orders order = getOrderWithDetailsOrThrow(orderId);
        if (order.getOrderRowSet() == null || order.getOrderRowSet().isEmpty()) {
            throw new BusinessRuleException("Cannot approve order id=" + orderId + " because it has no items");
        }
        if (employeeId != null) {
            Employee employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
            order.setEmployee(employee);
        }
        if (order.getEmployee() == null) {
            throw new BusinessRuleException("Cannot approve order id=" + orderId + " without an assigned employee");
        }
        order.setApproved(true);
        Orders saved = ordersRepository.save(order);
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public OrderDto unapprove(Long orderId) {
        Orders order = getOrderWithDetailsOrThrow(orderId);
        order.setApproved(false);
        Orders saved = ordersRepository.save(order);
        return modelMapper.map(saved, OrderDto.class);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Orders order = getOrderWithDetailsOrThrow(id);
        ensureOrderIsModifiable(order);
        ordersRepository.delete(order);
        log.info("Deleted order id={}", id);
    }

    private Orders getOrderWithDetailsOrThrow(Long id) {
        return ordersRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private Appliance getApplianceOrThrow(Long applianceId) {
        return applianceRepository.findById(applianceId)
                .orElseThrow(() -> new ResourceNotFoundException("Appliance not found with id: " + applianceId));
    }

    private void ensureOrderIsModifiable(Orders order) {
        if (Boolean.TRUE.equals(order.getApproved())) {
            throw new BusinessRuleException("Cannot modify or delete approved order id=" + order.getId());
        }
    }
}
