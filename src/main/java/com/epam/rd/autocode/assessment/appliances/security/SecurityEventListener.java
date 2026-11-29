package com.epam.rd.autocode.assessment.appliances.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SecurityEventListener {

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        log.info("Security event: user '{}' authenticated with authorities {}",
                event.getAuthentication().getName(),
                event.getAuthentication().getAuthorities());
    }

    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Security event: authentication failed for user '{}' - {}",
                event.getAuthentication().getName(),
                event.getException().getMessage());
    }

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        log.info("Security event: user '{}' signed out", event.getAuthentication().getName());
    }

    @EventListener
    public void onAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        String principal = event.getAuthentication() != null && event.getAuthentication().get() != null
                ? event.getAuthentication().get().getName()
                : "anonymous";
        log.warn("Security event: access denied for user '{}' on {}",
                principal,
                event.getObject());
    }
}
