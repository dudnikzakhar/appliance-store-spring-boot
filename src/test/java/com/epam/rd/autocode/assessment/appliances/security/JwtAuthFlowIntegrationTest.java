package com.epam.rd.autocode.assessment.appliances.security;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void databaseUserLoginIssuesStatelessJwtCookieAndAuthenticatesRequests() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "phobos@gmail.com")
                        .param("password", "Password123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        Cookie jwtCookie = loginResult.getResponse().getCookie("jwt");
        assertNotNull(jwtCookie, "Expected HttpOnly jwt cookie on login");
        assertTrue(jwtCookie.isHttpOnly());
        assertFalse(jwtCookie.getValue().isBlank());
        assertNull(loginResult.getRequest().getSession(false), "Stateless login must not create an HttpSession");

        mockMvc.perform(get("/orders").cookie(jwtCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"));

        mockMvc.perform(get("/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        MvcResult logoutResult = mockMvc.perform(post("/logout").with(csrf()).cookie(jwtCookie))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andReturn();

        Cookie cleared = logoutResult.getResponse().getCookie("jwt");
        assertNotNull(cleared);
        assertEquals(0, cleared.getMaxAge());
    }

    @Test
    void inMemoryAdminLoginAlsoIssuesValidJwtCookie() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin@store.com")
                        .param("password", "Admin123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        Cookie jwtCookie = loginResult.getResponse().getCookie("jwt");
        assertNotNull(jwtCookie);

        mockMvc.perform(get("/employees").cookie(jwtCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"));
    }
}
