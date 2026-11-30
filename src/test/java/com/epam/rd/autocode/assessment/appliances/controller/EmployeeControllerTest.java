package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeCreateDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EmployeeController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientRoleIsForbidden() throws Exception {
        mockMvc.perform(get("/employees")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listRendersEmployees() throws Exception {
        EmployeeDto dto = EmployeeDto.builder().id(1L).name("Phobos").email("phobos@gmail.com").department("Sales").build();
        when(employeeService.findAll(isNull(), eq("id"), eq("desc"), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attribute("sortBy", "id"))
                .andExpect(model().attribute("sortDir", "desc"))
                .andExpect(model().attributeExists("page", "employees"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listWithKeywordAndDepartmentSortPassesParamsToService() throws Exception {
        EmployeeDto dto = EmployeeDto.builder().id(1L).name("Phobos").email("phobos@gmail.com").department("Sales").build();
        when(employeeService.findAll(eq("sales"), eq("department"), eq("asc"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/employees")
                        .param("keyword", "sales")
                        .param("sortBy", "department")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attribute("keyword", "sales"))
                .andExpect(model().attribute("sortBy", "department"))
                .andExpect(model().attribute("sortDir", "asc"))
                .andExpect(model().attributeExists("page", "employees"));

        verify(employeeService).findAll(eq("sales"), eq("department"), eq("asc"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showCreateFormRendersNewEmployee() throws Exception {
        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));

        mockMvc.perform(get("/employees/add-employee").param("lang", "ua"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/add"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createValidEmployeeRedirects() throws Exception {
        when(employeeService.create(any(EmployeeCreateDto.class)))
                .thenReturn(EmployeeDto.builder().id(1L).name("Bob").email("bob@store.com").department("Sales").build());

        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .param("name", "Bob")
                        .param("email", "bob@store.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("department", "Sales"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createInvalidEmployeeReturnsForm() throws Exception {
        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .param("name", "")
                        .param("email", "bad")
                        .param("password", "weak")
                        .param("confirmPassword", "other")
                        .param("department", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeHasFieldErrors("employee", "name", "email", "password", "confirmPassword", "department"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createDuplicateEmployeeReturnsFormWithError() throws Exception {
        when(employeeService.create(any(EmployeeCreateDto.class)))
                .thenThrow(new DuplicateResourceException("Email exists"));

        mockMvc.perform(post("/employees/add-employee")
                        .with(csrf())
                        .param("name", "Bob")
                        .param("email", "bob@store.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("department", "Sales"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attribute("errorMessage", "Email exists"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showEditFormLoadsEmployee() throws Exception {
        when(employeeService.findById(1L))
                .thenReturn(EmployeeDto.builder().id(1L).name("Phobos").email("phobos@gmail.com").department("Sales").build());

        mockMvc.perform(get("/employees/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateValidEmployeeRedirects() throws Exception {
        when(employeeService.update(eq(1L), any(EmployeeDto.class)))
                .thenReturn(EmployeeDto.builder().id(1L).name("Phobos").email("phobos@gmail.com").department("Support").build());

        mockMvc.perform(post("/employees/1/edit")
                        .with(csrf())
                        .param("name", "Phobos")
                        .param("email", "phobos@gmail.com")
                        .param("department", "Support"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateInvalidEmployeeReturnsEditForm() throws Exception {
        mockMvc.perform(post("/employees/1/edit")
                        .with(csrf())
                        .param("name", "")
                        .param("email", "bad")
                        .param("department", "X"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"))
                .andExpect(model().attributeHasFieldErrors("employee", "name", "email", "department"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateDuplicateEmployeeReturnsEditFormWithError() throws Exception {
        when(employeeService.update(eq(1L), any(EmployeeDto.class)))
                .thenThrow(new DuplicateResourceException("Duplicate email"));

        mockMvc.perform(post("/employees/1/edit")
                        .with(csrf())
                        .param("name", "Phobos")
                        .param("email", "moon@gmail.com")
                        .param("department", "Sales"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/editEmployee"))
                .andExpect(model().attribute("errorMessage", "Duplicate email"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteEmployeeSuccessAndBusinessError() throws Exception {
        mockMvc.perform(post("/employees/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"))
                .andExpect(flash().attributeExists("successMessage"));

        doThrow(new BusinessRuleException("Assigned to orders")).when(employeeService).deleteById(2L);
        mockMvc.perform(post("/employees/2/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"))
                .andExpect(flash().attribute("errorMessage", "Assigned to orders"));
    }
}
