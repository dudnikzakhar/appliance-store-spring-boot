package com.epam.rd.autocode.assessment.appliances.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StrongPasswordValidatorTest {

    private StrongPasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new StrongPasswordValidator();
    }

    @Test
    void returnsTrueForNullOrBlankBecauseNotBlankHandlesIt() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
        assertTrue(validator.isValid("   ", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Strong1!",
            "Password123!",
            "Abcdef1@ghij",
            "Z9#mK2$pQ7&x",
            "A1b2c3d4_e5f6"
    })
    void returnsTrueForValidStrongPasswords(String password) {
        assertTrue(validator.isValid(password, null));
    }

    @Test
    void returnsTrueForMaxLength128StrongPassword() {
        String maxValid = "Aa1!" + "a".repeat(124);
        assertEquals(128, maxValid.length());
        assertTrue(validator.isValid(maxValid, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ab1!xyz",
            "alllower1!",
            "ALLUPPER1!",
            "NoDigits!!",
            "NoSpecial1",
            "Has Space1!",
            "weak"
    })
    void returnsFalseForWeakPasswords(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @Test
    void returnsFalseWhenExceeding128Characters() {
        String tooLong = "Aa1!" + "a".repeat(125);
        assertEquals(129, tooLong.length());
        assertFalse(validator.isValid(tooLong, null));
    }
}
