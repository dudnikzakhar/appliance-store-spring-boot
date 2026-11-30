package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrderServiceImpl(
                ordersRepository,
                clientRepository,
                employeeRepository,
                applianceRepository,
                new MapperConfig().modelMapper()
        );
    }

    @Test
    void addOrUpdateRowCalculatesAmountAndTotal() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>()).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto result = service.addOrUpdateRow(5L, OrderRowDto.builder().applianceId(10L).number(3L).build());

        assertEquals(1, result.getOrderRows().size());
        assertEquals(new BigDecimal("300.00"), result.getTotalAmount());
    }

    @Test
    void addOrUpdateRowBlocksOnApprovedOrder() {
        Orders approved = Orders.builder().id(5L).approved(true).orderRowSet(new HashSet<>()).build();
        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(approved));

        assertThrows(BusinessRuleException.class,
                () -> service.addOrUpdateRow(5L, OrderRowDto.builder().applianceId(10L).number(1L).build()));
    }

    @Test
    void approveBlocksEmptyOrder() {
        Orders empty = Orders.builder().id(5L).approved(false).orderRowSet(new HashSet<>()).build();
        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(empty));

        assertThrows(BusinessRuleException.class, () -> service.approve(5L, 2L));
    }

    @Test
    void approveAssignsEmployeeAndMarksApproved() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee employee = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "Sales");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(2L).amount(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto result = service.approve(5L, 2L);

        assertTrue(result.getApproved());
        assertEquals(2L, result.getEmployeeId());
        assertEquals("Phobos", result.getEmployeeName());
    }

    @Test
    void approveBlocksWhenNoEmployeeAssigned() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(2L).amount(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).employee(null).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));

        assertThrows(BusinessRuleException.class, () -> service.approve(5L, null));
        verify(ordersRepository, never()).save(any());
    }

    @Test
    void approveSucceedsWhenEmployeeAlreadyAssignedAndParamIsNull() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee employee = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "Sales");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(2L).amount(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).employee(employee).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto result = service.approve(5L, null);

        assertTrue(result.getApproved());
        assertEquals(2L, result.getEmployeeId());
    }

    @Test
    void assignEmployeeUpdatesUnapprovedOrderAndBlocksInvalidCases() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee employee = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "Sales");
        Orders unapproved = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>()).build();
        Orders approved = Orders.builder().id(6L).client(client).approved(true).orderRowSet(new HashSet<>()).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(unapproved));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto assigned = service.assignEmployee(5L, 2L);
        assertEquals(2L, assigned.getEmployeeId());
        assertEquals("Phobos", assigned.getEmployeeName());

        assertThrows(BusinessRuleException.class, () -> service.assignEmployee(5L, null));

        when(ordersRepository.findWithDetailsById(6L)).thenReturn(Optional.of(approved));
        assertThrows(BusinessRuleException.class, () -> service.assignEmployee(6L, 2L));
    }

    @Test
    void updateRowQuantityRecalculatesAmountAndBlocksInvalidOrApproved() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(2L).amount(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto updated = service.updateRowQuantity(5L, 1L, 4L);
        assertEquals(new BigDecimal("200.00"), updated.getTotalAmount());
        assertEquals(4L, updated.getOrderRows().get(0).getNumber());

        assertThrows(BusinessRuleException.class, () -> service.updateRowQuantity(5L, 1L, 0L));
        assertThrows(BusinessRuleException.class, () -> service.updateRowQuantity(5L, 1L, null));
        assertThrows(com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException.class,
                () -> service.updateRowQuantity(5L, 999L, 2L));

        order.setApproved(true);
        assertThrows(BusinessRuleException.class, () -> service.updateRowQuantity(5L, 1L, 3L));
    }

    @Test
    void deleteByIdBlocksApprovedOrder() {
        Orders approved = Orders.builder().id(5L).approved(true).orderRowSet(new HashSet<>()).build();
        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(approved));

        assertThrows(BusinessRuleException.class, () -> service.deleteById(5L));
        verify(ordersRepository, never()).delete(any(Orders.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void findMethodsReturnMappedPagesAndOrderOrThrow() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee employee = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "Sales");
        Orders order = Orders.builder().id(5L).client(client).employee(employee).approved(false).orderRowSet(new HashSet<>()).build();
        Pageable pageable = PageRequest.of(0, 10);

        when(ordersRepository.findAllByOrderByIdDesc(pageable)).thenReturn(new PageImpl<>(List.of(order)));
        when(ordersRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(order)));
        when(ordersRepository.findByClientIdOrderByIdDesc(1L, pageable)).thenReturn(new PageImpl<>(List.of(order)));
        when(ordersRepository.findByEmployeeIdOrderByIdDesc(2L, pageable)).thenReturn(new PageImpl<>(List.of(order)));
        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(ordersRepository.findWithDetailsById(99L)).thenReturn(Optional.empty());

        Page<OrderDto> allPage = service.findAll(pageable);
        Page<OrderDto> filteredPage = service.findAll(1L, 2L, false, pageable);
        Page<OrderDto> clientPage = service.findByClientId(1L, pageable);
        Page<OrderDto> employeePage = service.findByEmployeeId(2L, pageable);
        OrderDto found = service.findById(5L);

        assertEquals(1, allPage.getTotalElements());
        assertEquals(1, filteredPage.getTotalElements());
        assertEquals(1, clientPage.getTotalElements());
        assertEquals(1, employeePage.getTotalElements());
        assertEquals(5L, found.getId());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void createHandlesOptionalEmployeeAndRowsAndValidatesReferences() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee employee = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "Sales");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("40.00")).build();

        when(clientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(OrderDto.builder().clientId(99L).build()));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(OrderDto.builder().clientId(1L).employeeId(99L).build()));

        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> {
            Orders saved = inv.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        OrderDto minimal = service.create(OrderDto.builder().clientId(1L).orderRows(null).build());
        assertEquals(7L, minimal.getId());
        assertNull(minimal.getEmployeeId());
        assertTrue(minimal.getOrderRows().isEmpty());

        when(employeeRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(applianceRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(OrderDto.builder()
                        .clientId(1L)
                        .employeeId(2L)
                        .orderRows(List.of(OrderRowDto.builder().applianceId(999L).number(1L).build()))
                        .build()));

        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        OrderDto full = service.create(OrderDto.builder()
                .clientId(1L)
                .employeeId(2L)
                .orderRows(List.of(OrderRowDto.builder().applianceId(10L).number(3L).build()))
                .build());

        assertEquals(2L, full.getEmployeeId());
        assertEquals(1, full.getOrderRows().size());
        assertEquals(new BigDecimal("120.00"), full.getTotalAmount());
    }

    @Test
    void addOrUpdateRowUpdatesExistingApplianceRowAndSkipsNonMatchingRows() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance otherAppliance = Appliance.builder().id(20L).name("Other").price(new BigDecimal("10.00")).build();
        Appliance targetAppliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("100.00")).build();

        OrderRow nullApplianceRow = OrderRow.builder().id(1L).appliance(null).number(1L).amount(BigDecimal.ZERO).build();
        OrderRow differentRow = OrderRow.builder().id(2L).appliance(otherAppliance).number(1L).amount(new BigDecimal("10.00")).build();
        OrderRow matchingRow = OrderRow.builder().id(3L).appliance(targetAppliance).number(1L).amount(new BigDecimal("100.00")).build();

        Set<OrderRow> rows = new LinkedHashSet<>();
        rows.add(nullApplianceRow);
        rows.add(differentRow);
        rows.add(matchingRow);

        Orders order = Orders.builder().id(5L).client(client).approved(false).orderRowSet(rows).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(targetAppliance));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto result = service.addOrUpdateRow(5L, OrderRowDto.builder().applianceId(10L).number(4L).build());

        assertEquals(4L, matchingRow.getNumber());
        assertEquals(new BigDecimal("400.00"), matchingRow.getAmount());
        assertEquals(3, result.getOrderRows().size());
    }

    @Test
    void removeRowRemovesMatchingRowAndThrowsWhenMissingOrApproved() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(2L).amount(new BigDecimal("100.00")).build();
        Orders order = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(ResourceNotFoundException.class, () -> service.removeRow(5L, 999L));

        OrderDto result = service.removeRow(5L, 1L);
        assertTrue(result.getOrderRows().isEmpty());

        order.setApproved(true);
        assertThrows(BusinessRuleException.class, () -> service.removeRow(5L, 1L));
    }

    @Test
    void assignEmployeeAndApproveThrowWhenEmployeeMissingAndNullRowSetBlocked() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Appliance appliance = Appliance.builder().id(10L).name("Claw").price(new BigDecimal("50.00")).build();
        OrderRow row = OrderRow.builder().id(1L).appliance(appliance).number(1L).amount(new BigDecimal("50.00")).build();

        Orders nullRowsOrder = Orders.builder().id(8L).client(client).approved(false).orderRowSet(null).build();
        when(ordersRepository.findWithDetailsById(8L)).thenReturn(Optional.of(nullRowsOrder));
        assertThrows(BusinessRuleException.class, () -> service.approve(8L, 2L));

        Orders validOrder = Orders.builder().id(5L).client(client).approved(false).orderRowSet(new HashSet<>(Set.of(row))).build();
        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(validOrder));
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.assignEmployee(5L, 999L));
        assertThrows(ResourceNotFoundException.class, () -> service.approve(5L, 999L));
    }

    @Test
    void unapproveAndDeleteUnapprovedOrderSucceed() {
        Client client = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Orders order = Orders.builder().id(5L).client(client).approved(true).orderRowSet(new HashSet<>()).build();

        when(ordersRepository.findWithDetailsById(5L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto unapproved = service.unapprove(5L);
        assertFalse(unapproved.getApproved());

        service.deleteById(5L);
        verify(ordersRepository).delete(order);
    }
}
