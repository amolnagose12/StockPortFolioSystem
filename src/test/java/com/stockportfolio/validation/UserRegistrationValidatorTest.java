package com.stockportfolio.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("US1: User Registration Validator Tests")
class UserRegistrationValidatorTest {

    private UserRegistrationValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UserRegistrationValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "john.doe@example.com",
            "investor_123@stockmarket.co.in",
            "user+tag@domain.org",
            "first.last@sub.domain.com"
    })
    @DisplayName("Should accept valid email formats")
    void testValidEmails(String email) {
        assertTrue(validator.validateEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "plainaddress",
            "@missingusername.com",
            "username@.com",
            "username@domain",
            "username@domain.c",
            "",
            "   "
    })
    @DisplayName("Should reject invalid email formats")
    void testInvalidEmails(String email) {
        assertFalse(validator.validateEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Password@1",
            "Pass#word123",
            "Secure$99",
            "Admin%2024",
            "Test^Key1",
            "Alpha*Beta8",
            "Stock-Alert9",
            "User_Port1"
    })
    @DisplayName("Should accept valid passwords meeting all criteria")
    void testValidPasswords(String password) {
        assertTrue(validator.validatePassword(password));
    }

    @Test
    @DisplayName("Should reject password shorter than 8 characters")
    void testPasswordTooShort() {
        assertFalse(validator.validatePassword("Pass@1"));
    }

    @Test
    @DisplayName("Should reject password without uppercase letters")
    void testPasswordWithoutUppercase() {
        assertFalse(validator.validatePassword("password@123"));
    }

    @Test
    @DisplayName("Should reject password without lowercase letters")
    void testPasswordWithoutLowercase() {
        assertFalse(validator.validatePassword("PASSWORD@123"));
    }

    @Test
    @DisplayName("Should reject password without digits")
    void testPasswordWithoutDigit() {
        assertFalse(validator.validatePassword("Password@Special"));
    }

    @Test
    @DisplayName("Should reject password without allowed special character")
    void testPasswordWithoutSpecialChar() {
        assertFalse(validator.validatePassword("Password123"));
    }

    @Test
    @DisplayName("Should reject password with unsupported special character")
    void testPasswordWithUnsupportedSpecialChar() {
        // Only [@, #, $, %, ^, *, -, _] are allowed
        assertFalse(validator.validatePassword("Password!123"));
        assertFalse(validator.validatePassword("Password&123"));
    }
}
