package com.stockportfolio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockportfolio.config.JwtAuthenticationFilter;
import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.exception.DuplicateResourceException;
import com.stockportfolio.service.IAuthService;
import com.stockportfolio.service.impl.CustomUserDetailsService;
import com.stockportfolio.util.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@org.springframework.context.annotation.Import({com.stockportfolio.config.MessageConfig.class, com.stockportfolio.util.MessageUtil.class})
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("US1 & US2: Auth Controller REST API Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IAuthService IAuthService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("US1: POST /api/v1/auth/register - Success returns 201 Created with UserResponseDTO")
    void testRegisterSuccess() throws Exception {
        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("john_doe")
                .email("john.doe@example.com")
                .password("Password@123")
                .fullName("John Doe")
                .build();

        UserResponseDTO userResponse = UserResponseDTO.builder()
                .id(1L)
                .username("john_doe")
                .email("john.doe@example.com")
                .fullName("John Doe")
                .roles(Set.of("ROLE_USER"))
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(IAuthService.register(any(RegisterRequestDTO.class))).thenReturn(userResponse);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.username").value("john_doe"))
                .andExpect(jsonPath("$.data.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.data.fullName").value("John Doe"));
    }

    @Test
    @DisplayName("US1: POST /api/v1/auth/register - Duplicate username returns 409 Conflict")
    void testRegisterDuplicateUsername() throws Exception {
        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("john_doe")
                .email("john.doe@example.com")
                .password("Password@123")
                .fullName("John Doe")
                .build();

        when(IAuthService.register(any(RegisterRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("User name exists in DB"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User name exists in DB"));
    }

    @Test
    @DisplayName("US1: POST /api/v1/auth/register - Invalid email format returns 400 Bad Request")
    void testRegisterInvalidEmail() throws Exception {
        RegisterRequestDTO request = RegisterRequestDTO.builder()
                .username("john_doe")
                .email("invalid-email")
                .password("Password@123")
                .fullName("John Doe")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    @DisplayName("US2: POST /api/v1/auth/login - Success returns 202 Accepted with Access & Refresh tokens")
    void testLoginSuccess() throws Exception {
        LoginRequestDTO request = LoginRequestDTO.builder()
                .usernameOrEmail("john_doe")
                .password("Password@123")
                .build();

        AuthResponseDTO authResponse = AuthResponseDTO.builder()
                .accessToken("mock.access.token")
                .refreshToken("mock.refresh.token")
                .tokenType("Bearer")
                .expiresIn(86400L)
                .userId(1L)
                .username("john_doe")
                .email("john.doe@example.com")
                .fullName("John Doe")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(IAuthService.login(any(LoginRequestDTO.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("User logged in successfully"))
                .andExpect(jsonPath("$.data.accessToken").value("mock.access.token"))
                .andExpect(jsonPath("$.data.refreshToken").value("mock.refresh.token"))
                .andExpect(jsonPath("$.data.username").value("john_doe"));
    }

    @Test
    @DisplayName("US2: POST /api/v1/auth/refresh-token - Success returns new tokens")
    void testRefreshTokenSuccess() throws Exception {
        RefreshTokenRequestDTO request = RefreshTokenRequestDTO.builder()
                .refreshToken("valid.refresh.token")
                .build();

        AuthResponseDTO authResponse = AuthResponseDTO.builder()
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .tokenType("Bearer")
                .expiresIn(86400L)
                .userId(1L)
                .username("john_doe")
                .email("john.doe@example.com")
                .fullName("John Doe")
                .roles(Set.of("ROLE_USER"))
                .build();

        when(IAuthService.refreshToken(any(RefreshTokenRequestDTO.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Token refreshed successfully"))
                .andExpect(jsonPath("$.data.accessToken").value("new.access.token"))
                .andExpect(jsonPath("$.data.refreshToken").value("new.refresh.token"));
    }
}
