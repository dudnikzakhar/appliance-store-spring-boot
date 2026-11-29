package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ManufacturerController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientIsForbiddenFromManufacturers() throws Exception {
        mockMvc.perform(get("/manufacturers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listRendersManufacturersWithSearchKeyword() throws Exception {
        ManufacturerDto dto = ManufacturerDto.builder().id(1L).name("Samsung").build();
        when(manufacturerService.searchByName(eq("Sam"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/manufacturers").param("keyword", "Sam"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/manufacturers"))
                .andExpect(model().attributeExists("page", "manufacturers"))
                .andExpect(model().attribute("keyword", "Sam"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showCreateFormRendersForm() throws Exception {
        mockMvc.perform(get("/manufacturers/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));

        mockMvc.perform(get("/manufacturers/add-manufacturer").param("lang", "ua"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers/add"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createValidManufacturerRedirects() throws Exception {
        when(manufacturerService.create(any(ManufacturerDto.class)))
                .thenReturn(ManufacturerDto.builder().id(10L).name("Bosch").build());

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .param("name", "Bosch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createInvalidManufacturerReturnsFormWithErrors() throws Exception {
        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"));

        verifyNoInteractions(manufacturerService);
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createDuplicateManufacturerShowsFieldError() throws Exception {
        when(manufacturerService.create(any(ManufacturerDto.class)))
                .thenThrow(new DuplicateResourceException("Duplicate name"));

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .with(csrf())
                        .param("name", "Samsung"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"))
                .andExpect(model().attribute("errorMessage", "Duplicate name"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showEditFormLoadsExistingManufacturer() throws Exception {
        when(manufacturerService.findById(1L))
                .thenReturn(ManufacturerDto.builder().id(1L).name("Samsung").build());

        mockMvc.perform(get("/manufacturers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showEditFormReturns404WhenNotFound() throws Exception {
        when(manufacturerService.findById(99L)).thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/manufacturers/99/edit"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateValidManufacturerRedirects() throws Exception {
        when(manufacturerService.update(eq(1L), any(ManufacturerDto.class)))
                .thenReturn(ManufacturerDto.builder().id(1L).name("LG").build());

        mockMvc.perform(post("/manufacturers/1/edit")
                        .with(csrf())
                        .param("name", "LG"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateInvalidManufacturerReturnsFormWithId() throws Exception {
        mockMvc.perform(post("/manufacturers/1/edit")
                        .with(csrf())
                        .param("name", "A"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateDuplicateManufacturerReturnsFormWithError() throws Exception {
        when(manufacturerService.update(eq(1L), any(ManufacturerDto.class)))
                .thenThrow(new DuplicateResourceException("Already exists"));

        mockMvc.perform(post("/manufacturers/1/edit")
                        .with(csrf())
                        .param("name", "Samsung"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"))
                .andExpect(model().attribute("errorMessage", "Already exists"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteManufacturerSuccessRedirectsWithFlash() throws Exception {
        mockMvc.perform(post("/manufacturers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(manufacturerService).deleteById(1L);
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteReferencedManufacturerRedirectsWithErrorFlash() throws Exception {
        doThrow(new BusinessRuleException("In use")).when(manufacturerService).deleteById(1L);

        mockMvc.perform(post("/manufacturers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"))
                .andExpect(flash().attribute("errorMessage", "In use"));
    }
}
