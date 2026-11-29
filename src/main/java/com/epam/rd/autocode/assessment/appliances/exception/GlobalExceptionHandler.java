package com.epam.rd.autocode.assessment.appliances.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, HttpServletRequest request, Model model) {
        log.warn("404 Not Found at {}: {}", request.getRequestURI(), ex.getMessage());
        model.addAttribute("statusCode", HttpStatus.NOT_FOUND.value());
        model.addAttribute("errorTitle", msg("error.404.title"));
        model.addAttribute("errorMessage", msg("error.404.message"));
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, Model model) {
        log.warn("403 Access Denied at {}: {}", request.getRequestURI(), ex.getMessage());
        model.addAttribute("statusCode", HttpStatus.FORBIDDEN.value());
        model.addAttribute("errorTitle", msg("error.403.title"));
        model.addAttribute("errorMessage", msg("error.403.message"));
        return "error/403";
    }

    @ExceptionHandler({
            DuplicateResourceException.class,
            BusinessRuleException.class,
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(Exception ex, HttpServletRequest request, Model model) {
        log.warn("400 Bad Request at {}: {}", request.getRequestURI(), ex.getMessage());
        model.addAttribute("statusCode", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("errorTitle", msg("error.badRequest"));
        model.addAttribute("errorMessage", ex instanceof MethodArgumentTypeMismatchException
                ? msg("error.badRequest")
                : ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request, Model model) {
        log.warn("405 Method Not Allowed at {}: {}", request.getRequestURI(), ex.getMessage());
        model.addAttribute("statusCode", HttpStatus.METHOD_NOT_ALLOWED.value());
        model.addAttribute("errorTitle", msg("error.badRequest"));
        model.addAttribute("errorMessage", msg("error.badRequest"));
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, HttpServletRequest request, Model model) {
        log.error("500 Internal Server Error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        model.addAttribute("statusCode", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("errorTitle", msg("error.500.title"));
        model.addAttribute("errorMessage", msg("error.500.message"));
        return "error/500";
    }

    private String msg(String code) {
        return messageSource.getMessage(code, null, code, LocaleContextHolder.getLocale());
    }
}
