package com.epam.rd.autocode.assessment.appliances.validation;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import jakarta.validation.ClockProvider;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class PasswordsMatchValidatorTest {

    private PasswordsMatchValidator validator;
    private RecordingContext context;

    @BeforeEach
    void setUp() {
        validator = new PasswordsMatchValidator();
        PasswordsMatch annotation = ClientRegistrationDto.class.getAnnotation(PasswordsMatch.class);
        validator.initialize(annotation);
        context = new RecordingContext();
    }

    @Test
    void returnsTrueWhenTargetIsNull() {
        assertTrue(validator.isValid(null, context));
        assertFalse(context.defaultDisabled);
        assertNull(context.recordedTemplate);
    }

    @Test
    void returnsTrueWhenConfirmPasswordIsNullOrBlank() {
        ClientRegistrationDto nullConfirm = ClientRegistrationDto.builder()
                .password("Password1!")
                .confirmPassword(null)
                .build();
        ClientRegistrationDto blankConfirm = ClientRegistrationDto.builder()
                .password("Password1!")
                .confirmPassword("   ")
                .build();

        assertTrue(validator.isValid(nullConfirm, context));
        assertTrue(validator.isValid(blankConfirm, context));
        assertFalse(context.defaultDisabled);
    }

    @Test
    void returnsTrueWhenPasswordsMatch() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .password("Password1!")
                .confirmPassword("Password1!")
                .build();

        assertTrue(validator.isValid(dto, context));
        assertFalse(context.defaultDisabled);
        assertNull(context.recordedPropertyNode);
    }

    @Test
    void returnsFalseAndAttachesViolationToConfirmPasswordOnMismatch() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .password("Password1!")
                .confirmPassword("Different1!")
                .build();

        assertFalse(validator.isValid(dto, context));
        assertTrue(context.defaultDisabled);
        assertEquals("{validation.clientRegistration.confirmPassword.mismatch}", context.recordedTemplate);
        assertEquals("confirmPassword", context.recordedPropertyNode);
        assertTrue(context.violationAdded);
    }

    @Test
    void returnsFalseWhenPasswordIsNullAndConfirmPasswordIsPresent() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .password(null)
                .confirmPassword("Password1!")
                .build();

        assertFalse(validator.isValid(dto, context));
        assertEquals("confirmPassword", context.recordedPropertyNode);
        assertTrue(context.violationAdded);
    }

    private static final class RecordingContext implements ConstraintValidatorContext {
        boolean defaultDisabled;
        String recordedTemplate;
        String recordedPropertyNode;
        boolean violationAdded;

        @Override
        public void disableDefaultConstraintViolation() {
            this.defaultDisabled = true;
        }

        @Override
        public String getDefaultConstraintMessageTemplate() {
            return "";
        }

        @Override
        public ClockProvider getClockProvider() {
            return null;
        }

        @Override
        public ConstraintViolationBuilder buildConstraintViolationWithTemplate(String messageTemplate) {
            this.recordedTemplate = messageTemplate;
            return (ConstraintViolationBuilder) Proxy.newProxyInstance(
                    ConstraintViolationBuilder.class.getClassLoader(),
                    new Class<?>[]{ConstraintViolationBuilder.class},
                    (proxy, method, args) -> {
                        if ("addPropertyNode".equals(method.getName())) {
                            this.recordedPropertyNode = (String) args[0];
                            return Proxy.newProxyInstance(
                                    ConstraintViolationBuilder.NodeBuilderCustomizableContext.class.getClassLoader(),
                                    new Class<?>[]{ConstraintViolationBuilder.NodeBuilderCustomizableContext.class},
                                    (nodeProxy, nodeMethod, nodeArgs) -> {
                                        if ("addConstraintViolation".equals(nodeMethod.getName())) {
                                            this.violationAdded = true;
                                            return RecordingContext.this;
                                        }
                                        return nodeProxy;
                                    }
                            );
                        }
                        return proxy;
                    }
            );
        }

        @Override
        public <T> T unwrap(Class<T> type) {
            throw new UnsupportedOperationException();
        }
    }
}
