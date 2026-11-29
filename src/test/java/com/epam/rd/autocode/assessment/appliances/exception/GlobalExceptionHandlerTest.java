package com.epam.rd.autocode.assessment.appliances.exception;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.stereotype.Controller;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.DummyErrorController.class)
@Import({SecurityConfig.class, MainConfig.class, GlobalExceptionHandler.class, GlobalExceptionHandlerTest.DummyErrorController.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Controller
    static class DummyErrorController {
        @GetMapping("/test/not-found")
        public String notFound() {
            throw new ResourceNotFoundException("Missing item");
        }

        @GetMapping("/test/denied")
        public String denied() {
            throw new AccessDeniedException("Forbidden resource");
        }

        @GetMapping("/test/bad-request")
        public String badRequest() {
            throw new BusinessRuleException("Rule violated");
        }

        @GetMapping("/test/type/{id}")
        public String typeMismatch(@PathVariable Long id) {
            return "index";
        }

        @GetMapping("/test/boom")
        public String boom() {
            throw new RuntimeException("Sensitive internal database failure");
        }
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesResourceNotFoundWith404() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("statusCode", 404));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesAccessDeniedWith403() throws Exception {
        mockMvc.perform(get("/test/denied"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"))
                .andExpect(model().attribute("statusCode", 403));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesBusinessRuleExceptionWith400() throws Exception {
        mockMvc.perform(get("/test/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/error"))
                .andExpect(model().attribute("statusCode", 400))
                .andExpect(model().attribute("errorMessage", "Rule violated"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesTypeMismatchWith400() throws Exception {
        mockMvc.perform(get("/test/type/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/error"))
                .andExpect(model().attribute("statusCode", 400));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesUnexpectedExceptionWith500WithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(model().attribute("statusCode", 500))
                .andExpect(content().string(not(containsString("Sensitive internal database failure"))));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void handlesMethodNotAllowedWith405() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/test/not-found")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(view().name("error/error"))
                .andExpect(model().attribute("statusCode", 405));
    }

    @Test
    void customExceptionCauseConstructorsPreserveCause() {
        Throwable cause = new IllegalStateException("root");
        org.junit.jupiter.api.Assertions.assertSame(cause, new ResourceNotFoundException("m", cause).getCause());
        org.junit.jupiter.api.Assertions.assertSame(cause, new DuplicateResourceException("m", cause).getCause());
        org.junit.jupiter.api.Assertions.assertSame(cause, new BusinessRuleException("m", cause).getCause());
    }
}
