package com.epam.rd.autocode.assessment.appliances;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SeedDataPaginationIntegrationTest {

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private ApplianceService applianceService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private OrderService orderService;

    @Test
    void allMainEntitiesHave15SeededRecordsAndPaginate10PerPage() {
        var manufacturers = manufacturerService.findAll(PageRequest.of(0, 10));
        assertEquals(15, manufacturers.getTotalElements());
        assertEquals(10, manufacturers.getContent().size());
        assertEquals(2, manufacturers.getTotalPages());

        var appliances = applianceService.findAll(new ApplianceFilterDto());
        assertEquals(15, appliances.getTotalElements());
        assertEquals(10, appliances.getContent().size());
        assertEquals(2, appliances.getTotalPages());

        var clients = clientService.findAll(PageRequest.of(0, 10));
        assertEquals(15, clients.getTotalElements());
        assertEquals(10, clients.getContent().size());
        assertEquals(2, clients.getTotalPages());

        var employees = employeeService.findAll(PageRequest.of(0, 10));
        assertEquals(15, employees.getTotalElements());
        assertEquals(10, employees.getContent().size());
        assertEquals(2, employees.getTotalPages());

        var orders = orderService.findAll(PageRequest.of(0, 10));
        assertEquals(15, orders.getTotalElements());
        assertEquals(10, orders.getContent().size());
        assertEquals(2, orders.getTotalPages());

        Long firstClientId = clients.getContent().get(0).getId();
        Long firstEmployeeId = employees.getContent().get(0).getId();
        assertEquals(1, orderService.findAll(firstClientId, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, orderService.findAll(null, firstEmployeeId, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(8, orderService.findAll(null, null, true, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, orderService.findAll("mercury", null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, orderService.findAll("phobos", null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, orderService.findAll("DishMaster", null, null, null, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, orderService.findAll(String.valueOf(orders.getContent().get(0).getId()), null, null, null, PageRequest.of(0, 10)).getTotalElements());

        assertEquals(1, clientService.findAll("mercury", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, clientService.findAll(clients.getContent().get(0).getCard(), PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, clientService.findAll(String.valueOf(firstClientId), PageRequest.of(0, 10)).getTotalElements());

        assertEquals(1, employeeService.findAll("phobos", "id", "desc", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, employeeService.findAll(String.valueOf(firstEmployeeId), "id", "desc", PageRequest.of(0, 10)).getTotalElements());

        var employeesByDeptAsc = employeeService.findAll(null, "department", "asc", PageRequest.of(0, 15)).getContent();
        for (int i = 1; i < employeesByDeptAsc.size(); i++) {
            assertTrue(employeesByDeptAsc.get(i - 1).getDepartment().compareToIgnoreCase(employeesByDeptAsc.get(i).getDepartment()) <= 0);
        }

        var employeesByIdAsc = employeeService.findAll(null, "id", "asc", PageRequest.of(0, 15)).getContent();
        for (int i = 1; i < employeesByIdAsc.size(); i++) {
            assertTrue(employeesByIdAsc.get(i - 1).getId() < employeesByIdAsc.get(i).getId());
        }
    }
}
