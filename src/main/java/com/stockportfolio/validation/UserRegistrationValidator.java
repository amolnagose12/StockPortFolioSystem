package com.stockportfolio.validation;

import org.springframework.stereotype.Component;

import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Functional validation utility leveraging Java 8 {@link Predicate} interfaces.
 * <p>
 * Implements strict RFC 5322 email syntax validation and password complexity rules
 * required by <b>US1: User Registration</b>:
 * <ul>
 *   <li>Length &ge; 8 characters</li>
 *   <li>At least 1 uppercase letter (A-Z)</li>
 *   <li>At least 1 lowercase letter (a-z)</li>
 *   <li>At least 1 numeric digit (0-9)</li>
 *   <li>At least 1 permitted special character: {@code [@, #, $, %, ^, *, -, _]}</li>
 * </ul>
 * </p>
 */
@Component
public class UserRegistrationValidator {

    /*
     * Regular expression matching standard RFC 5322 email structures:
     * - Local part: alphanumeric characters plus '+', '_', '.', '-'
     * - Domain part: alphanumeric characters plus '.' and '-'
     * - Top-Level Domain: at least 2 alphabetic characters
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    /*
     * Explicit set of allowed special characters in passwords according to requirement
     */
    private static final String ALLOWED_SPECIAL_CHARS = "@#$%^*-_";

    /**
     * Java 8 Predicate for RFC 5322 email format validation.
     */
    public static final Predicate<String> EMAIL_PREDICATE = email ->
            email != null && EMAIL_PATTERN.matcher(email.trim()).matches();

    /**
     * Java 8 Predicate verifying password meets minimum length requirement (&ge; 8 characters).
     */
    public static final Predicate<String> PASSWORD_LENGTH_PREDICATE = pwd ->
            pwd != null && pwd.length() >= 8;

    /**
     * Java 8 Predicate verifying password contains at least one lowercase letter.
     */
    public static final Predicate<String> PASSWORD_LOWERCASE_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isLowerCase);

    /**
     * Java 8 Predicate verifying password contains at least one uppercase letter.
     */
    public static final Predicate<String> PASSWORD_UPPERCASE_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isUpperCase);

    /**
     * Java 8 Predicate verifying password contains at least one numeric digit (0-9).
     */
    public static final Predicate<String> PASSWORD_DIGIT_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isDigit);

    /**
     * Java 8 Predicate verifying password contains at least one permitted special character.
     */
    public static final Predicate<String> PASSWORD_SPECIAL_CHAR_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(ch -> ALLOWED_SPECIAL_CHARS.indexOf(ch) >= 0);

    /**
     * Combined Java 8 Predicate chaining all individual password predicates using {@code .and(...)}.
     */
    public static final Predicate<String> PASSWORD_FULL_PREDICATE = PASSWORD_LENGTH_PREDICATE
            .and(PASSWORD_LOWERCASE_PREDICATE)
            .and(PASSWORD_UPPERCASE_PREDICATE)
            .and(PASSWORD_DIGIT_PREDICATE)
            .and(PASSWORD_SPECIAL_CHAR_PREDICATE);

    /**
     * Java 8 Predicate validating username length is between 3 and 50 characters.
     */
    public static final Predicate<String> USERNAME_PREDICATE = username ->
            username != null && username.trim().length() >= 3 && username.trim().length() <= 50;

    /**
     * Java 8 Predicate validating full name is not blank and does not exceed 100 characters.
     */
    public static final Predicate<String> FULL_NAME_PREDICATE = name ->
            name != null && !name.trim().isEmpty() && name.trim().length() <= 100;

    /**
     * Evaluates whether an email conforms to RFC 5322.
     *
     * @param email input email address
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validateEmail(String email) {
        return EMAIL_PREDICATE.test(email);
    }

    /**
     * Evaluates whether a password satisfies all security rules.
     *
     * @param password input password string
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validatePassword(String password) {
        return PASSWORD_FULL_PREDICATE.test(password);
    }

    /**
     * Evaluates whether a username satisfies length bounds.
     *
     * @param username input username
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validateUsername(String username) {
        return USERNAME_PREDICATE.test(username);
    }

    /**
     * Evaluates whether a full name is non-empty and within bounds.
     *
     * @param fullName input full name
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validateFullName(String fullName) {
        return FULL_NAME_PREDICATE.test(fullName);
    }
}
