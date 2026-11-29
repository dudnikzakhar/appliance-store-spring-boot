package com.epam.rd.autocode.assessment.appliances.security;

import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-for-jwt-unit-tests-at-least-32-chars!";

    @Test
    void generatesAndValidatesTokenWithRoles() {
        JwtService service = new JwtService(SECRET, 60_000L, "jwt", false);

        String token = service.generateToken("phobos@gmail.com",
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));

        Optional<JWTClaimsSet> claimsOpt = service.parseAndValidate(token);
        assertTrue(claimsOpt.isPresent());
        assertEquals("phobos@gmail.com", claimsOpt.get().getSubject());
        assertEquals(List.of("ROLE_EMPLOYEE"), service.extractRoles(claimsOpt.get()));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService expiredService = new JwtService(SECRET, -1_000L, "jwt", false);
        String token = expiredService.generateToken("phobos@gmail.com", List.of());

        assertTrue(expiredService.parseAndValidate(token).isEmpty());
    }

    @Test
    void rejectsTamperedAndWrongSecretAndMalformedTokens() {
        JwtService serviceA = new JwtService(SECRET, 60_000L, "jwt", false);
        JwtService serviceB = new JwtService("completely-different-secret-key-for-jwt-tests!", 60_000L, "jwt", false);

        String token = serviceA.generateToken("admin@store.com", List.of());
        assertTrue(serviceB.parseAndValidate(token).isEmpty());
        assertTrue(serviceA.parseAndValidate(token + "tampered").isEmpty());
        assertTrue(serviceA.parseAndValidate("not.a.jwt").isEmpty());
        assertTrue(serviceA.parseAndValidate("").isEmpty());
        assertTrue(serviceA.parseAndValidate(null).isEmpty());
    }

    @Test
    void buildsHttpOnlyJwtAndClearCookies() {
        JwtService service = new JwtService(SECRET, 3_600_000L, "jwt", true);

        ResponseCookie cookie = service.buildJwtCookie("abc.def.ghi");
        assertEquals("jwt", cookie.getName());
        assertEquals("abc.def.ghi", cookie.getValue());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("Lax", cookie.getSameSite());
        assertEquals(3600L, cookie.getMaxAge().getSeconds());

        ResponseCookie cleared = service.buildClearJwtCookie();
        assertEquals("", cleared.getValue());
        assertEquals(0L, cleared.getMaxAge().getSeconds());
    }
}
