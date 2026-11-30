package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.*;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrdersController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class OrdersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private ClientService clientService;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void listAsStaffPassesAllFiltersAndLoadsDropdowns() throws Exception {
        when(orderService.findAll(eq("Mercury"), eq(1L), eq(2L), eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleOrder(10L, 1L, true))));
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/orders")
                        .param("keyword", "Mercury")
                        .param("clientId", "1")
                        .param("employeeId", "2")
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attribute("isStaff", true))
                .andExpect(model().attribute("keyword", "Mercury"))
                .andExpect(model().attributeExists("page", "orders", "clients", "employees"));
    }

    @Test
    @WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
    void listAsClientScopesToOwnOrders() throws Exception {
        when(clientService.findByEmail("mercury@gmail.com"))
                .thenReturn(ClientDto.builder().id(5L).name("Mercury").email("mercury@gmail.com").build());
        when(orderService.findAll(isNull(), eq(5L), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleOrder(10L, 5L, false))));

        mockMvc.perform(get("/orders").param("clientId", "999").param("employeeId", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attribute("isStaff", false));

        verify(orderService).findAll(isNull(), eq(5L), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "client@store.com", roles = "CLIENT")
    void listAsInMemoryClientNotInDbUsesNegativeOneFilter() throws Exception {
        when(clientService.findByEmail("client@store.com"))
                .thenThrow(new ResourceNotFoundException("Not in DB"));
        when(orderService.findAll(isNull(), eq(-1L), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"));

        verify(orderService).findAll(isNull(), eq(-1L), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void showCreateFormAsStaff() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attribute("isStaff", true));

        mockMvc.perform(get("/orders/add-order").param("lang", "ua"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/add"));
    }

    @Test
    @WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
    void showCreateFormAsClientPreFillsClient() throws Exception {
        when(clientService.findByEmail("mercury@gmail.com"))
                .thenReturn(ClientDto.builder().id(5L).name("Mercury").email("mercury@gmail.com").build());
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attribute("isStaff", false));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void createOrderAsStaffValidAndInvalid() throws Exception {
        when(orderService.create(any(OrderDto.class))).thenReturn(sampleOrder(10L, 1L, false));

        mockMvc.perform(post("/orders/add-order")
                        .with(csrf())
                        .param("clientId", "1")
                        .param("employeeId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"));

        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());
        mockMvc.perform(post("/orders/add-order").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attributeHasFieldErrors("order", "clientId"));
    }

    @Test
    @WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
    void createOrderAsClientOverridesClientId() throws Exception {
        when(clientService.findByEmail("mercury@gmail.com"))
                .thenReturn(ClientDto.builder().id(5L).name("Mercury").email("mercury@gmail.com").build());
        when(orderService.create(any(OrderDto.class))).thenReturn(sampleOrder(11L, 5L, false));

        mockMvc.perform(post("/orders/add-order")
                        .with(csrf())
                        .param("clientId", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/11/edit"));
    }

    @Test
    @WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
    void editOrderAllowsOwnerAndDeniesOtherClient() throws Exception {
        when(clientService.findByEmail("mercury@gmail.com"))
                .thenReturn(ClientDto.builder().id(5L).name("Mercury").email("mercury@gmail.com").build());
        when(orderService.findById(10L)).thenReturn(sampleOrder(10L, 5L, false));
        when(orderService.findById(20L)).thenReturn(sampleOrder(20L, 99L, false));

        mockMvc.perform(get("/orders/10/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attributeExists("order", "rows"));

        mockMvc.perform(get("/orders/20/edit"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void showChoiceApplianceAndAddIntoOrderFlows() throws Exception {
        OrderDto order = sampleOrder(10L, 5L, false);
        when(orderService.findById(10L)).thenReturn(order);
        when(applianceService.findAllList()).thenReturn(List.of(
                ApplianceDto.builder().id(1L).name("Claw").category(Category.BIG)
                        .manufacturerName("Samsung").powerType(PowerType.AC220).price(BigDecimal.TEN).build()
        ));

        mockMvc.perform(get("/orders/10/choice-appliance"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/choiceAppliance"))
                .andExpect(model().attributeExists("order", "ordersId", "appliances", "row"));

        when(orderService.addOrUpdateRow(eq(10L), any(OrderRowDto.class))).thenReturn(order);
        mockMvc.perform(post("/orders/10/add-into-order")
                        .with(csrf())
                        .param("applianceId", "1")
                        .param("number", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        mockMvc.perform(post("/orders/10/add-into-order")
                        .with(csrf())
                        .param("applianceId", "1")
                        .param("number", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/choice-appliance"))
                .andExpect(flash().attributeExists("errorMessage"));

        when(orderService.addOrUpdateRow(eq(10L), any(OrderRowDto.class)))
                .thenThrow(new BusinessRuleException("Order is approved"));
        mockMvc.perform(post("/orders/10/add-into-order")
                        .with(csrf())
                        .param("applianceId", "1")
                        .param("number", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attribute("errorMessage", "Order is approved"));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void removeRowSuccessAndError() throws Exception {
        OrderDto order = sampleOrder(10L, 5L, false);
        when(orderService.findById(10L)).thenReturn(order);
        when(orderService.removeRow(10L, 1L)).thenReturn(order);

        mockMvc.perform(post("/orders/10/rows/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        when(orderService.removeRow(10L, 2L)).thenThrow(new BusinessRuleException("Approved"));
        mockMvc.perform(post("/orders/10/rows/2/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attribute("errorMessage", "Approved"));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void approveAndUnapproveAsStaff() throws Exception {
        when(employeeService.findByEmail("phobos@gmail.com"))
                .thenReturn(EmployeeDto.builder().id(3L).name("Phobos").email("phobos@gmail.com").build());
        when(orderService.approve(10L, 3L)).thenReturn(sampleOrder(10L, 5L, true));

        mockMvc.perform(post("/orders/10/approve").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("successMessage"));
        verify(orderService).approve(10L, 3L);

        when(orderService.approve(11L, 7L)).thenThrow(new BusinessRuleException("Empty order"));
        mockMvc.perform(post("/orders/11/approve").with(csrf()).param("employeeId", "7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("errorMessage", "Empty order"));

        when(orderService.unapprove(10L)).thenReturn(sampleOrder(10L, 5L, false));
        mockMvc.perform(post("/orders/10/unapprove").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin@store.com", roles = "ADMIN")
    void approveAsInMemoryAdminHandlesMissingEmployeeRecord() throws Exception {
        when(employeeService.findByEmail("admin@store.com")).thenThrow(new ResourceNotFoundException("Not in DB"));
        when(orderService.approve(10L, null)).thenReturn(sampleOrder(10L, 5L, true));

        mockMvc.perform(post("/orders/10/approve").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService).approve(10L, null);
    }

    @Test
    @WithMockUser(username = "admin@store.com", roles = {"ADMIN", "EMPLOYEE"})
    void adminCanViewEmployeeDropdownAndAssignEmployee() throws Exception {
        when(orderService.findById(10L)).thenReturn(sampleOrder(10L, 5L, false));
        when(employeeService.findAll()).thenReturn(List.of(EmployeeDto.builder().id(3L).name("Phobos").build()));

        mockMvc.perform(get("/orders/10/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attributeExists("employees"));

        when(orderService.assignEmployee(10L, 3L)).thenReturn(sampleOrder(10L, 5L, false));
        mockMvc.perform(post("/orders/10/assign-employee").with(csrf()).param("employeeId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        mockMvc.perform(post("/orders/10/assign-employee").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        when(orderService.assignEmployee(10L, 4L)).thenThrow(new BusinessRuleException("Order approved"));
        mockMvc.perform(post("/orders/10/assign-employee").with(csrf()).param("employeeId", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attribute("errorMessage", "Order approved"));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void employeeCanSelfAssignOnlyAndClientIsForbidden() throws Exception {
        when(orderService.findById(10L)).thenReturn(sampleOrder(10L, 5L, false));
        when(employeeService.findByEmail("phobos@gmail.com"))
                .thenReturn(EmployeeDto.builder().id(3L).name("Phobos").email("phobos@gmail.com").build());
        when(orderService.assignEmployee(10L, 3L)).thenReturn(sampleOrder(10L, 5L, false));

        mockMvc.perform(get("/orders/10/edit"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentEmployeeId", 3L));

        mockMvc.perform(post("/orders/10/assign-employee").with(csrf()).param("employeeId", "999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("successMessage"));
        verify(orderService).assignEmployee(10L, 3L);

        when(employeeService.findByEmail("phobos@gmail.com")).thenThrow(new ResourceNotFoundException("Not found"));
        mockMvc.perform(post("/orders/10/assign-employee").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void staffCanUpdateRowQuantityAndHandlesValidationAndErrors() throws Exception {
        OrderDto order = sampleOrder(10L, 5L, false);
        when(orderService.updateRowQuantity(10L, 1L, 5L)).thenReturn(order);

        mockMvc.perform(post("/orders/10/rows/1/quantity").with(csrf()).param("number", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("successMessage"));
        verify(orderService).updateRowQuantity(10L, 1L, 5L);

        mockMvc.perform(post("/orders/10/rows/1/quantity").with(csrf()).param("number", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        mockMvc.perform(post("/orders/10/rows/1/quantity").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        when(orderService.updateRowQuantity(10L, 2L, 3L)).thenThrow(new BusinessRuleException("Approved"));
        mockMvc.perform(post("/orders/10/rows/2/quantity").with(csrf()).param("number", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/10/edit"))
                .andExpect(flash().attribute("errorMessage", "Approved"));
    }

    @Test
    @WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
    void clientCannotAssignApproveOrUnapprove() throws Exception {
        mockMvc.perform(post("/orders/10/rows/1/quantity").with(csrf()).param("number", "2")).andExpect(status().isForbidden());
        mockMvc.perform(post("/orders/10/assign-employee").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/orders/10/approve").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/orders/10/unapprove").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
    void deleteOrderSuccessAndBusinessError() throws Exception {
        when(orderService.findById(10L)).thenReturn(sampleOrder(10L, 5L, false));
        mockMvc.perform(post("/orders/10/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("successMessage"));

        when(orderService.findById(11L)).thenReturn(sampleOrder(11L, 5L, true));
        doThrow(new BusinessRuleException("Cannot delete approved")).when(orderService).deleteById(11L);
        mockMvc.perform(post("/orders/11/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("errorMessage", "Cannot delete approved"));
    }

    @Test
    @WithMockUser(username = "client@store.com", roles = "CLIENT")
    void inMemoryClientNotInDbHandlesCreateFormPostAndDeniedAccess() throws Exception {
        when(clientService.findByEmail("client@store.com")).thenThrow(new ResourceNotFoundException("Missing"));
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());
        when(orderService.findById(10L)).thenReturn(sampleOrder(10L, 5L, false));

        mockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"));

        mockMvc.perform(post("/orders/add-order").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attributeHasFieldErrors("order", "clientId"));

        mockMvc.perform(get("/orders/10/edit"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    @Test
    void directCallsWithNullAuthenticationHandleDefensiveBranches() {
        OrdersController controller = new OrdersController(orderService, clientService, employeeService, applianceService);
        when(orderService.findAll(isNull(), eq(-1L), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(orderService.approve(10L, null)).thenReturn(sampleOrder(10L, 5L, true));

        org.springframework.ui.ConcurrentModel model = new org.springframework.ui.ConcurrentModel();
        org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap redirect =
                new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap();

        String listView = controller.list(null, null, null, null, Pageable.unpaged(), null, model);
        org.junit.jupiter.api.Assertions.assertEquals("order/orders", listView);

        String approveRedirect = controller.approve(10L, null, null, redirect);
        org.junit.jupiter.api.Assertions.assertEquals("redirect:/orders", approveRedirect);

        String assignRedirect = controller.assignEmployee(10L, null, null, redirect);
        org.junit.jupiter.api.Assertions.assertEquals("redirect:/orders/10/edit", assignRedirect);
        org.junit.jupiter.api.Assertions.assertEquals(
                "No employee profile found for current user",
                redirect.getFlashAttributes().get("errorMessage"));
    }

    private OrderDto sampleOrder(Long id, Long clientId, boolean approved) {
        return OrderDto.builder()
                .id(id)
                .clientId(clientId)
                .clientName("Mercury")
                .employeeId(3L)
                .employeeName("Phobos")
                .approved(approved)
                .orderRows(List.of(OrderRowDto.builder()
                        .id(1L).applianceId(1L).applianceName("Claw")
                        .appliancePrice(new BigDecimal("100.00"))
                        .number(2L).amount(new BigDecimal("200.00")).build()))
                .totalAmount(new BigDecimal("200.00"))
                .build();
    }
}
