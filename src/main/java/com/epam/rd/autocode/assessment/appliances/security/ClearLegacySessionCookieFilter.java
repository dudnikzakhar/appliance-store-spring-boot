package com.epam.rd.autocode.assessment.appliances.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Expires any leftover {@code JSESSIONID} cookie sent by the browser so only stateless cookies
 * ({@code jwt}, {@code XSRF-TOKEN}, {@code app_lang}) remain.
 */
@RequiredArgsConstructor
public class ClearLegacySessionCookieFilter extends OncePerRequestFilter {

    private static final String JSESSIONID = "JSESSIONID";

    private final boolean cookieSecure;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && uri.startsWith(request.getContextPath() + "/h2-console");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (JSESSIONID.equalsIgnoreCase(cookie.getName())) {
                    String path = request.getContextPath();
                    if (path == null || path.isEmpty()) {
                        path = "/";
                    }
                    ResponseCookie expired = ResponseCookie.from(cookie.getName(), "")
                            .httpOnly(true)
                            .secure(cookieSecure)
                            .path(path)
                            .maxAge(0)
                            .sameSite("Lax")
                            .build();
                    response.addHeader(HttpHeaders.SET_COOKIE, expired.toString());
                    break;
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
