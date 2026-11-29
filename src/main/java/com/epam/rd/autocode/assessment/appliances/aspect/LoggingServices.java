package com.epam.rd.autocode.assessment.appliances.aspect;

import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;

@Slf4j
@Aspect
@Component
public class LoggingServices {

    private static final long SLOW_EXECUTION_MS = 500L;

    private static final Map<String, String> ACTION_LABELS = Map.of(
            "create", "created",
            "register", "registered",
            "update", "updated",
            "deleteById", "deleted",
            "approve", "approved",
            "unapprove", "unapproved",
            "assignEmployee", "assigned employee to",
            "updateRowQuantity", "updated item quantity in",
            "addOrUpdateRow", "updated items in",
            "removeRow", "removed item from"
    );

    @Pointcut("execution(* com.epam.rd.autocode.assessment.appliances.service.impl.*.*(..))")
    public void serviceLayer() {
    }

    @Pointcut("@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public void loggableMethods() {
    }

    @Around("serviceLayer() || loggableMethods()")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String entityName = className.replace("ServiceImpl", "");
        String methodName = joinPoint.getSignature().getName();
        String actor = resolveCurrentActor();

        log.debug("[user={}] Entering {}.{}() with {} arg(s)",
                actor, className, methodName, joinPoint.getArgs().length);

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsedMs = System.currentTimeMillis() - start;

            if (ACTION_LABELS.containsKey(methodName)) {
                String action = ACTION_LABELS.get(methodName);
                if (result != null) {
                    log.info("{} {} by {}: {}", entityName, action, actor, summarizeResult(result));
                } else {
                    log.info("{} {} by {} (args={})", entityName, action, actor, Arrays.toString(joinPoint.getArgs()));
                }
            }

            if (elapsedMs > SLOW_EXECUTION_MS) {
                log.warn("[user={}] Slow execution detected in {}.{}(): {} ms",
                        actor, className, methodName, elapsedMs);
            } else {
                log.debug("[user={}] Completed {}.{}() in {} ms", actor, className, methodName, elapsedMs);
            }

            return result;
        } catch (ResourceNotFoundException | DuplicateResourceException | BusinessRuleException | AccessDeniedException ex) {
            log.warn("[user={}] Business/security warning in {}.{}(): {} - {}",
                    actor, className, methodName, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        } catch (Throwable ex) {
            log.error("[user={}] Unexpected error in {}.{}(): {}",
                    actor, className, methodName, ex.getMessage(), ex);
            throw ex;
        }
    }

    private String resolveCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "anonymous";
        }
        return auth.getName();
    }

    private String summarizeResult(Object result) {
        String text = result.toString();
        return text.length() > 160 ? text.substring(0, 160) + "..." : text;
    }
}
