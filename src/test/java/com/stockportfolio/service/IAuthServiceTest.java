package com.stockportfolio.service;

import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.enums.Role;
import com.stockportfolio.entity.User;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.DuplicateResourceException;
import com.stockportfolio.mapper.UserMapper;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.service.impl.AuthServiceImpl;
import com.stockportfolio.util.JwtTokenProvider;
import com.stockportfolio.validation.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("US1 & US2: Auth Service Tests")
class IAuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private UserValidator userValidator;

    @Spy
    private UserMapper userMapper = new UserMapper();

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
    private AuthServiceImpl authService;

    private RegisterRequestDTO validRegisterRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        validRegisterRequest = RegisterRequestDTO.builder()
                .username("john_investor")
                .email("john.investor@example.com")
                .password("StrongPass@123")
                .fullName("John Investor")
                .build();

        savedUser = User.builder()
                .id(1L)
                .username("john_investor")
                .email("john.investor@example.com")
                .password("encodedPassword")
                .fullName("John Investor")
                .roles(new HashSet<>(Collections.singletonList(Role.ROLE_USER)))
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("US1: Register should successfully save user and return UserResponseDTO")
    void testRegisterSuccess() {
        doNothing().when(userValidator).validateRegistration(validRegisterRequest);
        when(passwordEncoder.encode("StrongPass@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponseDTO response = authService.register(validRegisterRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("john_investor", response.getUsername());
        assertEquals("john.investor@example.com", response.getEmail());
        assertEquals("John Investor", response.getFullName());
        assertTrue(response.getRoles().contains("ROLE_USER"));
        verify(userValidator, times(1)).validateRegistration(validRegisterRequest);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("US1: Register should throw BadRequestException when validator throws BadRequestException")
    void testRegisterValidationFailure() {
        doThrow(new BadRequestException("Email id format is not correct"))
                .when(userValidator).validateRegistration(validRegisterRequest);

        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                authService.register(validRegisterRequest)
        );

        assertEquals("Email id format is not correct", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("US1: Register should throw DuplicateResourceException when username/email exists")
    void testRegisterDuplicateResource() {
        doThrow(new DuplicateResourceException("User name exists in DB"))
                .when(userValidator).validateRegistration(validRegisterRequest);

        DuplicateResourceException exception = assertThrows(DuplicateResourceException.class, () ->
                authService.register(validRegisterRequest)
        );

        assertEquals("User name exists in DB", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("US2: Login should authenticate and return Access Token and Refresh Token")
    void testLoginSuccess() {
        LoginRequestDTO loginRequest = LoginRequestDTO.builder()
                .usernameOrEmail("john_investor")
                .password("StrongPass@123")
                .build();

        when(userRepository.findByUsername("john_investor")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("StrongPass@123", "encodedPassword")).thenReturn(true);
        when(tokenProvider.generateAccessTokenFromUsername(eq("john_investor"), anyList())).thenReturn("jwt.access.token");
        when(tokenProvider.generateRefreshTokenFromUsername("john_investor")).thenReturn("jwt.refresh.token");
        when(tokenProvider.getAccessTokenExpirationMs()).thenReturn(86400000L);

        AuthResponseDTO response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("jwt.access.token", response.getAccessToken());
        assertEquals("jwt.refresh.token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals("john_investor", response.getUsername());
    }

    @Test
    @DisplayName("US2: Login should throw BadCredentialsException when password does not match")
    void testLoginInvalidPassword() {
        LoginRequestDTO loginRequest = LoginRequestDTO.builder()
                .usernameOrEmail("john_investor")
                .password("WrongPassword@123")
                .build();

        when(userRepository.findByUsername("john_investor")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("WrongPassword@123", "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("US2: Login should throw BadCredentialsException when user not found")
    void testLoginUserNotFound() {
        LoginRequestDTO loginRequest = LoginRequestDTO.builder()
                .usernameOrEmail("nonexistent_user")
                .password("StrongPass@123")
                .build();

        when(userRepository.findByUsername("nonexistent_user")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("nonexistent_user")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("US2: Refresh token should generate new access and refresh tokens")
    void testRefreshTokenSuccess() {
        RefreshTokenRequestDTO refreshRequest = RefreshTokenRequestDTO.builder()
                .refreshToken("valid.refresh.token")
                .build();

        when(tokenProvider.validateToken("valid.refresh.token")).thenReturn(true);
        when(tokenProvider.getUsernameFromToken("valid.refresh.token")).thenReturn("john_investor");
        when(userRepository.findByUsername("john_investor")).thenReturn(Optional.of(savedUser));
        when(tokenProvider.generateAccessTokenFromUsername(eq("john_investor"), anyList())).thenReturn("new.access.token");
        when(tokenProvider.generateRefreshTokenFromUsername("john_investor")).thenReturn("new.refresh.token");
        when(tokenProvider.getAccessTokenExpirationMs()).thenReturn(86400000L);

        AuthResponseDTO response = authService.refreshToken(refreshRequest);

        assertNotNull(response);
        assertEquals("new.access.token", response.getAccessToken());
        assertEquals("new.refresh.token", response.getRefreshToken());
    }
}
