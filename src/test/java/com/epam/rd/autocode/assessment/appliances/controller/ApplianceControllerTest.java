package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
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

@WebMvcTest(controllers = ApplianceController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class ApplianceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCanBrowseAppliances() throws Exception {
        ApplianceDto dto = sampleApplianceDto();
        when(manufacturerService.findAll()).thenReturn(List.of(new ManufacturerDto(1L, "Samsung")));
        when(applianceService.findAll(any(ApplianceFilterDto.class))).thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/appliances").param("q", "Claw"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attributeExists("page", "appliances", "categories", "powerTypes", "manufacturers"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void listWithInvalidFilterFallsBackToDefaultPage() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());
        when(applianceService.findAll(any(ApplianceFilterDto.class))).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/appliances").param("minPrice", "-10").param("size", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attributeExists("page", "appliances"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listWhenPriceRangeInvalidShowsErrorAndFallbackPage() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());
        when(applianceService.findAll(any(ApplianceFilterDto.class)))
                .thenThrow(new BusinessRuleException("Min > Max"))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/appliances").param("minPrice", "500").param("maxPrice", "100"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attribute("errorMessage", "Min > Max"))
                .andExpect(model().attributeExists("page", "appliances"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCannotAccessAddApplianceForm() throws Exception {
        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showCreateFormPopulatesOptions() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of(new ManufacturerDto(1L, "Samsung")));

        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "powerTypes", "manufacturers"));

        mockMvc.perform(get("/appliances/add-appliance").param("lang", "ua"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances/add"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createValidApplianceRedirects() throws Exception {
        when(applianceService.create(any(ApplianceFormDto.class))).thenReturn(sampleApplianceDto());

        mockMvc.perform(post("/appliances/add-appliance")
                        .with(csrf())
                        .param("name", "Claw")
                        .param("category", "BIG")
                        .param("model", "CL-600")
                        .param("manufacturerId", "1")
                        .param("powerType", "ACCUMULATOR")
                        .param("characteristic", "Cordless")
                        .param("description", "Great unit")
                        .param("power", "600")
                        .param("price", "199.99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createInvalidApplianceReturnsFormWithErrors() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        mockMvc.perform(post("/appliances/add-appliance")
                        .with(csrf())
                        .param("name", "")
                        .param("power", "-5")
                        .param("price", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeHasFieldErrors("appliance", "name", "power", "price", "category", "manufacturerId"))
                .andExpect(model().attributeExists("categories", "powerTypes", "manufacturers"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showEditFormLoadsFormDto() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of(new ManufacturerDto(1L, "Samsung")));
        when(applianceService.findFormById(1L)).thenReturn(ApplianceFormDto.builder().id(1L).name("Claw").build());

        mockMvc.perform(get("/appliances/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "powerTypes", "manufacturers"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateValidApplianceRedirects() throws Exception {
        when(applianceService.update(eq(1L), any(ApplianceFormDto.class))).thenReturn(sampleApplianceDto());

        mockMvc.perform(post("/appliances/1/edit")
                        .with(csrf())
                        .param("name", "Claw Pro")
                        .param("category", "BIG")
                        .param("model", "CL-700")
                        .param("manufacturerId", "1")
                        .param("powerType", "AC220")
                        .param("characteristic", "Quiet")
                        .param("power", "700")
                        .param("price", "250.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateInvalidApplianceReturnsForm() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        mockMvc.perform(post("/appliances/1/edit")
                        .with(csrf())
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeHasFieldErrors("appliance", "name"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteApplianceSuccessAndBusinessRuleError() throws Exception {
        mockMvc.perform(post("/appliances/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"))
                .andExpect(flash().attributeExists("successMessage"));

        doThrow(new BusinessRuleException("Used in order")).when(applianceService).deleteById(2L);
        mockMvc.perform(post("/appliances/2/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"))
                .andExpect(flash().attribute("errorMessage", "Used in order"));
    }

    private ApplianceDto sampleApplianceDto() {
        return ApplianceDto.builder()
                .id(1L)
                .name("Claw")
                .category(Category.BIG)
                .model("CL-600")
                .manufacturerId(1L)
                .manufacturerName("Samsung")
                .powerType(PowerType.ACCUMULATOR)
                .characteristic("Cordless")
                .description("Desc")
                .power(600)
                .price(new BigDecimal("199.99"))
                .build();
    }
}
