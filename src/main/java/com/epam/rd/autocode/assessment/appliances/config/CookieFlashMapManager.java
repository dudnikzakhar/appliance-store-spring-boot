package com.epam.rd.autocode.assessment.appliances.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.AbstractFlashMapManager;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stateless {@link org.springframework.web.servlet.FlashMapManager} backed by a short-lived,
 * HMAC-signed HttpOnly cookie instead of an {@code HttpSession}, preventing {@code JSESSIONID}
 * creation on redirect-with-flash flows.
 */
@Slf4j
public class CookieFlashMapManager extends AbstractFlashMapManager {

    public static final String DEFAULT_COOKIE_NAME = "app_flash";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final TypeReference<List<StoredFlashMap>> STORED_LIST_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;
    private final byte[] signingKey;
    private final String cookieName;
    private final boolean cookieSecure;

    public CookieFlashMapManager(ObjectMapper objectMapper, String secret, boolean cookieSecure) {
        this(objectMapper, secret, DEFAULT_COOKIE_NAME, cookieSecure);
    }

    public CookieFlashMapManager(ObjectMapper objectMapper, String secret, String cookieName, boolean cookieSecure) {
        this.objectMapper = objectMapper;
        this.signingKey = deriveKey(secret);
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
        setFlashMapTimeout(60);
    }

    @Override
    protected List<FlashMap> retrieveFlashMaps(HttpServletRequest request) {
        String rawCookie = findCookieValue(request);
        if (rawCookie == null || rawCookie.isBlank()) {
            return null;
        }
        int dotIdx = rawCookie.indexOf('.');
        if (dotIdx <= 0 || dotIdx == rawCookie.length() - 1) {
            return null;
        }
        String payload = rawCookie.substring(0, dotIdx);
        String signature = rawCookie.substring(dotIdx + 1);
        byte[] expectedSig = sign(payload);
        byte[] providedSig;
        try {
            providedSig = Base64.getUrlDecoder().decode(signature);
        } catch (IllegalArgumentException ex) {
            return null;
        }
        if (!MessageDigest.isEqual(expectedSig, providedSig)) {
            log.warn("Rejected flash cookie with invalid signature on {}", request.getRequestURI());
            return null;
        }

        try {
            byte[] jsonBytes = Base64.getUrlDecoder().decode(payload);
            List<StoredFlashMap> storedMaps = objectMapper.readValue(jsonBytes, STORED_LIST_TYPE);
            if (storedMaps == null || storedMaps.isEmpty()) {
                return null;
            }
            List<FlashMap> result = new ArrayList<>(storedMaps.size());
            for (StoredFlashMap stored : storedMaps) {
                FlashMap flashMap = new FlashMap();
                flashMap.setTargetRequestPath(stored.targetRequestPath());
                if (stored.targetRequestParams() != null) {
                    MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
                    stored.targetRequestParams().forEach((k, v) -> {
                        if (v != null) {
                            params.put(k, new ArrayList<>(v));
                        }
                    });
                    flashMap.addTargetRequestParams(params);
                }
                flashMap.setExpirationTime(stored.expirationTime());
                if (stored.attributes() != null) {
                    flashMap.putAll(stored.attributes());
                }
                result.add(flashMap);
            }
            return result;
        } catch (IllegalArgumentException | IOException ex) {
            log.debug("Failed to decode flash cookie: {}", ex.getMessage());
            return null;
        }
    }

    @Override
    protected void updateFlashMaps(List<FlashMap> flashMaps,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        List<FlashMap> active = flashMaps == null
                ? List.of()
                : flashMaps.stream().filter(fm -> !fm.isExpired()).toList();

        if (active.isEmpty()) {
            if (findCookieValue(request) != null) {
                response.addHeader(HttpHeaders.SET_COOKIE, buildClearCookie().toString());
            }
            return;
        }

        List<StoredFlashMap> stored = new ArrayList<>(active.size());
        for (FlashMap fm : active) {
            Map<String, List<String>> params = new LinkedHashMap<>();
            fm.getTargetRequestParams().forEach((k, v) -> params.put(k, new ArrayList<>(v)));
            Map<String, Object> attrs = new LinkedHashMap<>(fm);
            stored.add(new StoredFlashMap(fm.getTargetRequestPath(), params, fm.getExpirationTime(), attrs));
        }

        try {
            byte[] jsonBytes = objectMapper.writeValueAsBytes(stored);
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(jsonBytes);
            String sig = Base64.getUrlEncoder().withoutPadding().encodeToString(sign(payload));
            ResponseCookie cookie = ResponseCookie.from(cookieName, payload + "." + sig)
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .path("/")
                    .maxAge(Duration.ofSeconds(getFlashMapTimeout()))
                    .sameSite("Lax")
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        } catch (IOException ex) {
            log.warn("Failed to serialize flash attributes to cookie: {}", ex.getMessage());
        }
    }

    private ResponseCookie buildClearCookie() {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }

    private String findCookieValue(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private byte[] sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to sign flash cookie", ex);
        }
    }

    private static byte[] deriveKey(String secret) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(("flash:" + secret).getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private record StoredFlashMap(
            String targetRequestPath,
            Map<String, List<String>> targetRequestParams,
            long expirationTime,
            Map<String, Object> attributes
    ) {
    }
}
