package com.epam.rd.autocode.assessment.appliances.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.FlashMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CookieFlashMapManagerTest {

    private final CookieFlashMapManager manager =
            new CookieFlashMapManager(new ObjectMapper(), "test-secret-key-for-flash-cookies-12345", false);

    @Test
    void savesAndConsumesFlashMapWithoutCreatingHttpSession() {
        MockHttpServletRequest postRequest = new MockHttpServletRequest("POST", "/appliances/add-appliance");
        MockHttpServletResponse postResponse = new MockHttpServletResponse();

        FlashMap out = new FlashMap();
        out.setTargetRequestPath("/appliances");
        out.put("successMessage", "Appliance created successfully");

        manager.saveOutputFlashMap(out, postRequest, postResponse);

        assertNull(postRequest.getSession(false), "Saving flash attributes must not create an HttpSession");
        String setCookie = postResponse.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.startsWith(CookieFlashMapManager.DEFAULT_COOKIE_NAME + "="));
        assertTrue(setCookie.contains("HttpOnly"));
        assertTrue(setCookie.contains("SameSite=Lax"));

        String cookieVal = extractCookieValue(setCookie);

        MockHttpServletRequest getRequest = new MockHttpServletRequest("GET", "/appliances");
        getRequest.setCookies(new Cookie(CookieFlashMapManager.DEFAULT_COOKIE_NAME, cookieVal));
        MockHttpServletResponse getResponse = new MockHttpServletResponse();

        FlashMap retrieved = manager.retrieveAndUpdate(getRequest, getResponse);

        assertNull(getRequest.getSession(false), "Retrieving flash attributes must not create an HttpSession");
        assertNotNull(retrieved);
        assertEquals("Appliance created successfully", retrieved.get("successMessage"));

        String clearHeader = getResponse.getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(clearHeader, "Consumed flash cookie must be immediately cleared");
        assertTrue(clearHeader.contains("Max-Age=0"));
    }

    @Test
    void rejectsTamperedFlashCookie() {
        MockHttpServletRequest postRequest = new MockHttpServletRequest("POST", "/clients/add");
        MockHttpServletResponse postResponse = new MockHttpServletResponse();

        FlashMap out = new FlashMap();
        out.setTargetRequestPath("/clients");
        out.put("successMessage", "Client created");
        manager.saveOutputFlashMap(out, postRequest, postResponse);

        String validVal = extractCookieValue(postResponse.getHeader(HttpHeaders.SET_COOKIE));
        String tamperedVal = "A" + validVal.substring(1);

        MockHttpServletRequest getRequest = new MockHttpServletRequest("GET", "/clients");
        getRequest.setCookies(new Cookie(CookieFlashMapManager.DEFAULT_COOKIE_NAME, tamperedVal));
        MockHttpServletResponse getResponse = new MockHttpServletResponse();

        assertNull(manager.retrieveAndUpdate(getRequest, getResponse));
        assertNull(getRequest.getSession(false));
    }

    @Test
    void doesNotEmitCookieWhenNoFlashCookiePresentOnNormalGet() {
        MockHttpServletRequest getRequest = new MockHttpServletRequest("GET", "/appliances");
        MockHttpServletResponse getResponse = new MockHttpServletResponse();

        assertNull(manager.retrieveAndUpdate(getRequest, getResponse));
        assertTrue(getResponse.getHeaders(HttpHeaders.SET_COOKIE).isEmpty());
        assertNull(getRequest.getSession(false));
    }

    private String extractCookieValue(String setCookieHeader) {
        int eq = setCookieHeader.indexOf('=');
        int semi = setCookieHeader.indexOf(';');
        return setCookieHeader.substring(eq + 1, semi > 0 ? semi : setCookieHeader.length());
    }
}
