package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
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

@WebMvcTest(controllers = ClientController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientRoleIsForbidden() throws Exception {
        mockMvc.perform(get("/clients")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listRendersClients() throws Exception {
        ClientDto dto = ClientDto.builder().id(1L).name("Mercury").email("mercury@gmail.com").card("5326-1111").build();
        when(clientService.findAll(isNull(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attributeExists("page", "clients"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void listWithKeywordPassesKeywordToService() throws Exception {
        ClientDto dto = ClientDto.builder().id(1L).name("Mercury").email("mercury@gmail.com").card("5326-1111").build();
        when(clientService.findAll(eq("mercury"), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(get("/clients").param("keyword", "mercury"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attribute("keyword", "mercury"))
                .andExpect(model().attributeExists("page", "clients"));

        verify(clientService).findAll(eq("mercury"), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showCreateFormRendersNewClient() throws Exception {
        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void switchingLanguageOnAddClientUrlRedirectsAndPreservesUkrainianLocale() throws Exception {
        var result = mockMvc.perform(get("/clients/add-client").param("lang", "ua"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients/add"))
                .andExpect(cookie().value("app_lang", "uk"))
                .andReturn();

        var langCookie = result.getResponse().getCookie("app_lang");
        mockMvc.perform(get("/clients/add").cookie(langCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Новий клієнт")));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createValidClientRedirects() throws Exception {
        when(clientService.register(any(ClientRegistrationDto.class)))
                .thenReturn(ClientDto.builder().id(1L).name("Alice").email("alice@mail.com").card("5326-1234").build());

        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .param("name", "Alice")
                        .param("email", "alice@mail.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("card", "5326-1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createInvalidClientReturnsForm() throws Exception {
        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .param("name", "")
                        .param("email", "bad")
                        .param("password", "weak")
                        .param("confirmPassword", "diff")
                        .param("card", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeHasFieldErrors("client", "name", "email", "password", "confirmPassword", "card"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void createDuplicateOrBusinessErrorShowsMessage() throws Exception {
        when(clientService.register(any(ClientRegistrationDto.class)))
                .thenThrow(new DuplicateResourceException("Email taken"));

        mockMvc.perform(post("/clients/add-client")
                        .with(csrf())
                        .param("name", "Alice")
                        .param("email", "alice@mail.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("card", "5326-1234"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attribute("errorMessage", "Email taken"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showEditFormLoadsClient() throws Exception {
        when(clientService.findById(1L))
                .thenReturn(ClientDto.builder().id(1L).name("Mercury").email("mercury@gmail.com").card("5326-1111").build());

        mockMvc.perform(get("/clients/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateValidClientRedirects() throws Exception {
        when(clientService.update(eq(1L), any(ClientDto.class)))
                .thenReturn(ClientDto.builder().id(1L).name("Mercury 2").email("mercury@gmail.com").card("5326-1111").build());

        mockMvc.perform(post("/clients/1/edit")
                        .with(csrf())
                        .param("name", "Mercury 2")
                        .param("email", "mercury@gmail.com")
                        .param("card", "5326-1111"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateInvalidClientReturnsEditForm() throws Exception {
        mockMvc.perform(post("/clients/1/edit")
                        .with(csrf())
                        .param("name", "A")
                        .param("email", "not-email")
                        .param("card", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"))
                .andExpect(model().attributeHasFieldErrors("client", "name", "email", "card"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateDuplicateClientReturnsEditFormWithError() throws Exception {
        when(clientService.update(eq(1L), any(ClientDto.class)))
                .thenThrow(new DuplicateResourceException("Card in use"));

        mockMvc.perform(post("/clients/1/edit")
                        .with(csrf())
                        .param("name", "Mercury")
                        .param("email", "mercury@gmail.com")
                        .param("card", "5326-2222"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/editClient"))
                .andExpect(model().attribute("errorMessage", "Card in use"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteClientSuccessAndBusinessError() throws Exception {
        mockMvc.perform(post("/clients/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"))
                .andExpect(flash().attributeExists("successMessage"));

        doThrow(new BusinessRuleException("Has orders")).when(clientService).deleteById(2L);
        mockMvc.perform(post("/clients/2/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"))
                .andExpect(flash().attribute("errorMessage", "Has orders"));
    }
}
