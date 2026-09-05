package com.stockportfolio.validation;

import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.DuplicateResourceException;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.util.MessageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validation component for user management business rules.
 * <p>
 * Enforces:
 * <ul>
 *   <li>Database uniqueness check for username (US1).</li>
 *   <li>Database uniqueness check for email (US1).</li>
 *   <li>Functional regex-based format verification for RFC 5322 emails.</li>
 *   <li>Password complexity verification using Java 8 {@link java.util.function.Predicate}.</li>
 * </ul>
 * Uses {@link MessageUtil} to dynamically resolve validation error messages from MessageSource.
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;
    private final MessageUtil messageUtil;

    /**
     * Validates all registration requirements against business rules and database constraints.
     * <p>
     * <b>Validation Sequence:</b>
     * <ol>
     *   <li>Verifies if username is already registered in DB &rarr; throws {@link DuplicateResourceException}.</li>
     *   <li>Verifies if email is already registered in DB &rarr; throws {@link DuplicateResourceException}.</li>
     *   <li>Evaluates email against RFC 5322 regex predicate &rarr; throws {@link BadRequestException}.</li>
     *   <li>Evaluates password against length and character composition predicates &rarr; throws {@link BadRequestException}.</li>
     * </ol>
     * </p>
     *
     * @param request the registration request DTO
     * @throws DuplicateResourceException if username or email is already registered
     * @throws BadRequestException if email or password does not satisfy security rules
     */
    public void validateRegistration(RegisterRequestDTO request) {
        /*
         * 1. Check uniqueness of username in the database
         */
        if (userRepository.existsByUsername(request.getUsername().trim())) {
            log.warn("Validation failed: User name exists in DB: {}", request.getUsername());
            throw new DuplicateResourceException(messageUtil.getMessage("validation.user.username.exists"));
        }

        /*
         * 2. Check uniqueness of email address in the database (case-insensitive)
         */
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            log.warn("Validation failed: Email id exists in DB: {}", request.getEmail());
            throw new DuplicateResourceException(messageUtil.getMessage("validation.user.email.exists"));
        }

        /*
         * 3. Validate email format using RFC 5322 functional Predicate
         */
        if (!UserRegistrationValidator.EMAIL_PREDICATE.test(request.getEmail().trim())) {
            log.warn("Validation failed: Email id format is not correct for: {}", request.getEmail());
            throw new BadRequestException(messageUtil.getMessage("validation.user.email.invalid"));
        }

        /*
         * 4. Validate password complexity using combined Java 8 Predicates:
         *    - Minimum 8 characters
         *    - At least 1 uppercase letter (A-Z)
         *    - At least 1 lowercase letter (a-z)
         *    - At least 1 numeric digit (0-9)
         *    - At least 1 special character [@, #, $, %, ^, *, -, _]
         */
        if (!UserRegistrationValidator.PASSWORD_FULL_PREDICATE.test(request.getPassword())) {
            log.warn("Validation failed: Password rule violation for username: {}", request.getUsername());
            throw new BadRequestException(messageUtil.getMessage("validation.user.password.invalid"));
        }
    }
}
