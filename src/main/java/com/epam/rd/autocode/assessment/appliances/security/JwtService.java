package com.epam.rd.autocode.assessment.appliances.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class JwtService {

    private static final String ROLES_CLAIM = "roles";

    private final byte[] secretKey;
    private final long expirationMs;
    private final String cookieName;
    private final boolean cookieSecure;

    public JwtService(String secret, long expirationMs, String cookieName, boolean cookieSecure) {
        this.secretKey = deriveKey(secret);
        this.expirationMs = expirationMs;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    public String generateToken(Authentication authentication) {
        return generateToken(authentication.getName(), authentication.getAuthorities());
    }

    public String generateToken(String username, Collection<? extends GrantedAuthority> authorities) {
        List<String> roles = authorities == null
                ? Collections.emptyList()
                : authorities.stream().map(GrantedAuthority::getAuthority).toList();

        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(username)
                .claim(ROLES_CLAIM, roles)
                .issueTime(now)
                .expirationTime(expiry)
                .build();

        try {
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            signedJWT.sign(new MACSigner(secretKey));
            return signedJWT.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException("Failed to sign JWT token", ex);
        }
    }

    public Optional<JWTClaimsSet> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(signedJWT.getHeader().getAlgorithm())) {
                return Optional.empty();
            }
            if (!signedJWT.verify(new MACVerifier(secretKey))) {
                return Optional.empty();
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            if (claims.getSubject() == null || claims.getSubject().isBlank()
                    || expiration == null || !expiration.after(new Date())) {
                return Optional.empty();
            }
            return Optional.of(claims);
        } catch (ParseException | JOSEException ex) {
            return Optional.empty();
        }
    }

    public List<String> extractRoles(JWTClaimsSet claims) {
        try {
            List<String> roles = claims.getStringListClaim(ROLES_CLAIM);
            return roles != null ? roles : Collections.emptyList();
        } catch (ParseException ex) {
            return Collections.emptyList();
        }
    }

    public String getCookieName() {
        return cookieName;
    }

    public ResponseCookie buildJwtCookie(String token) {
        return ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofMillis(expirationMs))
                .sameSite("Lax")
                .build();
    }

    public ResponseCookie buildClearJwtCookie() {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }

    private static byte[] deriveKey(String secret) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
