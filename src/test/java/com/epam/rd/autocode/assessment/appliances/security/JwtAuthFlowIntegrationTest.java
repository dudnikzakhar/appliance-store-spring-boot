package com.epam.rd.autocode.assessment.appliances.security;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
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
        LoginSession session = performLogin("phobos@gmail.com", "Password123!");

        assertTrue(session.jwtCookie().isHttpOnly());
        assertFalse(session.jwtCookie().getValue().isBlank());
        assertNull(session.loginResult().getRequest().getSession(false), "Stateless login must not create an HttpSession");

        MvcResult ordersResult = mockMvc.perform(get("/orders").cookie(session.jwtCookie(), session.xsrfCookie()))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andReturn();

        assertNull(ordersResult.getResponse().getCookie("XSRF-TOKEN"),
                "Authenticated GET must not clear or rotate existing XSRF-TOKEN cookie");

        mockMvc.perform(get("/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        String logoutCsrf = extractCsrfToken(ordersResult.getResponse().getContentAsString(), "/logout");
        assertNotNull(logoutCsrf);

        MvcResult logoutResult = mockMvc.perform(post("/logout")
                        .cookie(session.jwtCookie(), session.xsrfCookie())
                        .param("_csrf", logoutCsrf))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andReturn();

        Cookie cleared = logoutResult.getResponse().getCookie("jwt");
        assertNotNull(cleared);
        assertEquals(0, cleared.getMaxAge());
    }

    @Test
    void inMemoryAdminLoginAlsoIssuesValidJwtCookie() throws Exception {
        LoginSession session = performLogin("admin@store.com", "Admin123!");

        mockMvc.perform(get("/employees").cookie(session.jwtCookie(), session.xsrfCookie()))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"));
    }

    @Test
    @Transactional
    void realCookieCsrfFlowSurvivesAuthenticatedGetsAndFaviconBeforePost() throws Exception {
        LoginSession session = performLogin("admin@store.com", "Admin123!");

        MvcResult addFormGet = mockMvc.perform(get("/appliances/add")
                        .cookie(session.jwtCookie(), session.xsrfCookie()))
                .andExpect(status().isOk())
                .andReturn();
        assertNull(addFormGet.getResponse().getCookie("XSRF-TOKEN"));

        MvcResult faviconGet = mockMvc.perform(get("/favicon.ico")
                        .cookie(session.jwtCookie(), session.xsrfCookie()))
                .andExpect(status().isNotFound())
                .andReturn();
        assertNull(faviconGet.getResponse().getCookie("XSRF-TOKEN"),
                "Background GET /favicon.ico must not wipe XSRF-TOKEN");

        String addCsrfParam = extractCsrfToken(addFormGet.getResponse().getContentAsString(), "/appliances/add-appliance");
        assertNotNull(addCsrfParam);

        mockMvc.perform(post("/appliances/add-appliance")
                        .cookie(session.jwtCookie(), session.xsrfCookie())
                        .param("name", "CsrfTestKettle")
                        .param("model", "CTK-1")
                        .param("category", "SMALL")
                        .param("manufacturerId", "1")
                        .param("powerType", "AC220")
                        .param("power", "1500")
                        .param("price", "79.99")
                        .param("characteristic", "Stainless steel")
                        .param("description", "Fast boil")
                        .param("_csrf", addCsrfParam))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));
    }

    private LoginSession performLogin(String username, String password) throws Exception {
        MvcResult loginGet = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie xsrfCookie = loginGet.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(xsrfCookie);
        String csrfParam = extractCsrfToken(loginGet.getResponse().getContentAsString(), "/login");
        assertNotNull(csrfParam);

        MvcResult loginPost = mockMvc.perform(post("/login")
                        .cookie(xsrfCookie)
                        .param("username", username)
                        .param("password", password)
                        .param("_csrf", csrfParam))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        Cookie jwtCookie = loginPost.getResponse().getCookie("jwt");
        assertNotNull(jwtCookie, "Expected HttpOnly jwt cookie on login");
        return new LoginSession(jwtCookie, xsrfCookie, loginPost);
    }

    private String extractCsrfToken(String html, String formAction) {
        int actionIdx = html.indexOf(formAction);
        if (actionIdx < 0) {
            return null;
        }
        Matcher matcher = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html.substring(actionIdx));
        return matcher.find() ? matcher.group(1) : null;
    }

    private record LoginSession(Cookie jwtCookie, Cookie xsrfCookie, MvcResult loginResult) {
    }
}
