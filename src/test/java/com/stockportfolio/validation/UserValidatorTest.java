package com.stockportfolio.validation;

import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.DuplicateResourceException;
import com.stockportfolio.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("US1: User Validator Tests")
class UserValidatorTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private UserRegistrationValidator registrationValidator = new UserRegistrationValidator();

    @Spy
    private com.stockportfolio.util.MessageUtil messageUtil = createMessageUtil();

    private static com.stockportfolio.util.MessageUtil createMessageUtil() {
        org.springframework.context.support.ReloadableResourceBundleMessageSource source = new org.springframework.context.support.ReloadableResourceBundleMessageSource();
        source.setBasename("classpath:messages");
        source.setDefaultEncoding("UTF-8");
        source.setUseCodeAsDefaultMessage(true);
        return new com.stockportfolio.util.MessageUtil(source);
    }

    @InjectMocks
    private UserValidator userValidator;

    private RegisterRequestDTO validRequest;

    @BeforeEach
    void setUp() {
        validRequest = RegisterRequestDTO.builder()
                .username("john_investor")
                .email("john.investor@example.com")
                .password("StrongPass@123")
                .fullName("John Investor")
                .build();
    }

    @Test
    @DisplayName("Should pass validation for valid request")
    void testValidateRegistrationSuccess() {
        when(userRepository.existsByUsername("john_investor")).thenReturn(false);
        when(userRepository.existsByEmail("john.investor@example.com")).thenReturn(false);

        assertDoesNotThrow(() -> userValidator.validateRegistration(validRequest));
    }

    @Test
    @DisplayName("Should throw BadRequestException for invalid email")
    void testInvalidEmail() {
        validRequest.setEmail("invalid-email-format");

        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userValidator.validateRegistration(validRequest)
        );

        assertEquals("Email id format is not correct", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw BadRequestException for invalid password")
    void testInvalidPassword() {
        validRequest.setPassword("simplepass");

        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userValidator.validateRegistration(validRequest)
        );

        assertTrue(exception.getMessage().contains("Password is not following rule"));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when username exists")
    void testDuplicateUsername() {
        when(userRepository.existsByUsername("john_investor")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () ->
                userValidator.validateRegistration(validRequest)
        );

        assertEquals("User name exists in DB", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when email exists")
    void testDuplicateEmail() {
        when(userRepository.existsByUsername("john_investor")).thenReturn(false);
        when(userRepository.existsByEmail("john.investor@example.com")).thenReturn(true);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () ->
                userValidator.validateRegistration(validRequest)
        );

        assertEquals("Email id exists in DB", exception.getMessage());
    }
}
