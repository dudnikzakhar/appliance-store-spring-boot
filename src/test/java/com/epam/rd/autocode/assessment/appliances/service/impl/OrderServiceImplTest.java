package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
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

import java.math.BigDecimal;
import java.util.HashSet;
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
}
