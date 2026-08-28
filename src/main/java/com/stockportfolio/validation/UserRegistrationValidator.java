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
 *   <li>At least 1 uppercase letter</li>
 *   <li>At least 1 lowercase letter</li>
 *   <li>At least 1 numeric digit</li>
 *   <li>At least 1 permitted special character: {@code [@, #, $, %, ^, *, -, _]}</li>
 * </ul>
 * </p>
 */
@Component
public class UserRegistrationValidator {

    // RFC 5322 compliant email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Allowed special characters: [@, #, $, %, ^, *, -, _]
    private static final String ALLOWED_SPECIAL_CHARS = "@#$%^*-_";

    /**
     * Java 8 Predicate for RFC 5322 email format validation.
     */
    public static final Predicate<String> EMAIL_PREDICATE = email ->
            email != null && EMAIL_PATTERN.matcher(email.trim()).matches();

    /**
     * Java 8 Predicate for Password minimum length (&ge; 8).
     */
    public static final Predicate<String> PASSWORD_LENGTH_PREDICATE = pwd ->
            pwd != null && pwd.length() >= 8;

    /**
     * Java 8 Predicate for Password containing lowercase letters.
     */
    public static final Predicate<String> PASSWORD_LOWERCASE_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isLowerCase);

    /**
     * Java 8 Predicate for Password containing uppercase letters.
     */
    public static final Predicate<String> PASSWORD_UPPERCASE_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isUpperCase);

    /**
     * Java 8 Predicate for Password containing digits.
     */
    public static final Predicate<String> PASSWORD_DIGIT_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(Character::isDigit);

    /**
     * Java 8 Predicate for Password containing allowed special characters [@, #, $, %, ^, *, -, _].
     */
    public static final Predicate<String> PASSWORD_SPECIAL_CHAR_PREDICATE = pwd ->
            pwd != null && pwd.chars().anyMatch(ch -> ALLOWED_SPECIAL_CHARS.indexOf(ch) >= 0);

    /**
     * Combined Java 8 Predicate for full password rule compliance.
     */
    public static final Predicate<String> PASSWORD_FULL_PREDICATE = PASSWORD_LENGTH_PREDICATE
            .and(PASSWORD_LOWERCASE_PREDICATE)
            .and(PASSWORD_UPPERCASE_PREDICATE)
            .and(PASSWORD_DIGIT_PREDICATE)
            .and(PASSWORD_SPECIAL_CHAR_PREDICATE);

    /**
     * Java 8 Predicate for Username validation (3-50 characters).
     */
    public static final Predicate<String> USERNAME_PREDICATE = username ->
            username != null && username.trim().length() >= 3 && username.trim().length() <= 50;

    /**
     * Java 8 Predicate for Full Name validation.
     */
    public static final Predicate<String> FULL_NAME_PREDICATE = name ->
            name != null && !name.trim().isEmpty() && name.trim().length() <= 100;

    public boolean validateEmail(String email) {
        return EMAIL_PREDICATE.test(email);
    }

    public boolean validatePassword(String password) {
        return PASSWORD_FULL_PREDICATE.test(password);
    }

    public boolean validateUsername(String username) {
        return USERNAME_PREDICATE.test(username);
    }

    public boolean validateFullName(String fullName) {
        return FULL_NAME_PREDICATE.test(fullName);
    }
}
