package com.epam.rd.autocode.assessment.appliances.security;

import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            TokenSource tokenSource = extractToken(request);
            if (tokenSource != null) {
                Optional<JWTClaimsSet> claimsOpt = jwtService.parseAndValidate(tokenSource.token());
                if (claimsOpt.isPresent()) {
                    JWTClaimsSet claims = claimsOpt.get();
                    List<SimpleGrantedAuthority> authorities = jwtService.extractRoles(claims).stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList();

                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            claims.getSubject(),
                            null,
                            authorities
                    );
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    log.warn("Security event: invalid or expired JWT rejected on {}", request.getRequestURI());
                    if (tokenSource.fromCookie()) {
                        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.buildClearJwtCookie().toString());
                    }
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private TokenSource extractToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return new TokenSource(header.substring(BEARER_PREFIX.length()).trim(), false);
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (jwtService.getCookieName().equals(cookie.getName())
                        && cookie.getValue() != null
                        && !cookie.getValue().isBlank()) {
                    return new TokenSource(cookie.getValue(), true);
                }
            }
        }
        return null;
    }

    private record TokenSource(String token, boolean fromCookie) {
    }
}
