package com.stockportfolio.validation;

import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.DuplicateResourceException;
import com.stockportfolio.repository.UserRepository;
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
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;

    /**
     * Validates all registration requirements against business rules and database constraints.
     *
     * @param request the registration request DTO
     * @throws DuplicateResourceException if username or email is already registered
     * @throws BadRequestException if email or password does not satisfy security rules
     */
    public void validateRegistration(RegisterRequestDTO request) {
        // 1. Check uniqueness in database
        if (userRepository.existsByUsername(request.getUsername().trim())) {
            log.warn("Validation failed: User name exists in DB: {}", request.getUsername());
            throw new DuplicateResourceException("User name exists in DB");
        }

        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            log.warn("Validation failed: Email id exists in DB: {}", request.getEmail());
            throw new DuplicateResourceException("Email id exists in DB");
        }

        // 2. Validate email format using Java 8 functional Predicate (US1)
        if (!UserRegistrationValidator.EMAIL_PREDICATE.test(request.getEmail().trim())) {
            log.warn("Validation failed: Email id format is not correct for: {}", request.getEmail());
            throw new BadRequestException("Email id format is not correct");
        }

        // 3. Validate password complexity using Java 8 functional Predicate (US1)
        if (!UserRegistrationValidator.PASSWORD_FULL_PREDICATE.test(request.getPassword())) {
            log.warn("Validation failed: Password rule violation for username: {}", request.getUsername());
            throw new BadRequestException("Password is not following rule - min 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char (@,#,$,%,^,*,-,_)");
        }
    }
}
