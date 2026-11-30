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
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loginPageIsAccessibleToAnonymous() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void registerFormRendersWithEmptyDto() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("registration"));
    }

    @Test
    void registerValidClientRedirectsToLogin() throws Exception {
        when(clientService.register(any(ClientRegistrationDto.class)))
                .thenReturn(ClientDto.builder().id(1L).name("Alice").email("alice@mail.com").card("5326-9999").build());

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "Alice")
                        .param("email", "alice@mail.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("card", "5326-9999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"))
                .andExpect(flash().attribute("registered", true));

        verify(clientService).register(any(ClientRegistrationDto.class));
    }

    @Test
    void registerWithValidationErrorsReturnsRegisterView() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "A")
                        .param("email", "bad-email")
                        .param("password", "weak")
                        .param("confirmPassword", "different")
                        .param("card", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registration", "name", "email", "password", "confirmPassword", "card"));

        verifyNoInteractions(clientService);
    }

    @Test
    void registerDuplicateEmailShowsErrorOnRegisterView() throws Exception {
        when(clientService.register(any(ClientRegistrationDto.class)))
                .thenThrow(new DuplicateResourceException("Email already exists"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "Alice")
                        .param("email", "alice@mail.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("card", "5326-9999"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attribute("errorMessage", "Email already exists"));
    }

    @Test
    void registerBusinessRuleErrorShowsErrorOnRegisterView() throws Exception {
        when(clientService.register(any(ClientRegistrationDto.class)))
                .thenThrow(new BusinessRuleException("Password mismatch"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("name", "Alice")
                        .param("email", "alice@mail.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!")
                        .param("card", "5326-9999"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attribute("errorMessage", "Password mismatch"));
    }

    @Test
    void accessDeniedRenders403View() throws Exception {
        mockMvc.perform(get("/access-denied"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/403"));

        mockMvc.perform(post("/access-denied").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("error/403"));
    }
}
