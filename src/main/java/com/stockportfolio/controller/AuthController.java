package com.stockportfolio.controller;

import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.ResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsible for managing user authentication lifecycle.
 * <p>
 * Implements user stories:
 * <ul>
 *   <li><b>US1: User Registration</b> - Registers new user with validated credentials.</li>
 *   <li><b>US2: User Login &amp; Authentication</b> - Verifies credentials and issues JWT Access &amp; Refresh tokens.</li>
 * </ul>
 * All endpoints return a standardized {@link ResponseDTO} wrapper.
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for User Registration, Authentication & Token Management (US1, US2)")
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a new user in the system (US1).
     * <p>
     * Validates input parameters (RFC 5322 email, password complexity, DB uniqueness),
     * hashes password with BCrypt, saves user with ROLE_USER, and returns the created user details.
     * </p>
     *
     * @param request the registration request containing username, email, password, and full name
     * @return 201 CREATED status with a {@link ResponseDTO} containing {@link UserResponseDTO}
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user (US1)", description = "Creates a new user account with validated credentials and encrypted password")
    public ResponseEntity<ResponseDTO<UserResponseDTO>> register(@Valid @RequestBody RegisterRequestDTO request) {
        log.info("REST request to register user: {}", request.getUsername());
        UserResponseDTO response = authService.register(request);
        return new ResponseEntity<>(new ResponseDTO<>("User registered successfully", response), HttpStatus.CREATED);
    }

    /**
     * Authenticates an existing user and returns JWT access and refresh tokens (US2).
     * <p>
     * Validates user credentials against BCrypt hashed passwords and issues:
     * <ul>
     *   <li><b>Access Token</b>: For authenticating subsequent API requests.</li>
     *   <li><b>Refresh Token</b>: For obtaining new access tokens without requiring re-login.</li>
     * </ul>
     * </p>
     *
     * @param request the login request containing username/email and password
     * @return 202 ACCEPTED status with a {@link ResponseDTO} containing {@link AuthResponseDTO}
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user and get Access & Refresh tokens (US2)", description = "Verifies username/email & password and returns JWT Access Token and Refresh Token")
    public ResponseEntity<ResponseDTO<AuthResponseDTO>> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("REST request to login user: {}", request.getUsernameOrEmail());
        AuthResponseDTO response = authService.login(request);
        return new ResponseEntity<>(new ResponseDTO<>("User logged in successfully", response), HttpStatus.ACCEPTED);
    }

    /**
     * Generates a new Access Token and Refresh Token using a valid Refresh Token.
     * <p>
     * Allows client applications to maintain persistent user sessions without prompting
     * the user for credentials when the short-lived access token expires.
     * </p>
     *
     * @param request the refresh token request containing the valid refresh token string
     * @return 200 OK status with a {@link ResponseDTO} containing fresh {@link AuthResponseDTO}
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh Access Token", description = "Provides a new Access Token and Refresh Token using a valid Refresh Token")
    public ResponseEntity<ResponseDTO<AuthResponseDTO>> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO request) {
        log.info("REST request to refresh JWT access token");
        AuthResponseDTO response = authService.refreshToken(request);
        return new ResponseEntity<>(new ResponseDTO<>("Token refreshed successfully", response), HttpStatus.OK);
    }

    /**
     * Retrieves the profile details of the currently authenticated user.
     *
     * @param userDetails the authenticated principal injected from the JWT security context
     * @return 200 OK status with a {@link ResponseDTO} containing {@link UserResponseDTO}
     */
    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile", description = "Returns details of the logged in user")
    public ResponseEntity<ResponseDTO<UserResponseDTO>> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("REST request to get profile for authenticated user: {}", userDetails.getUsername());
        UserResponseDTO response = authService.getCurrentUser(userDetails.getUsername());
        return new ResponseEntity<>(new ResponseDTO<>("User profile retrieved successfully", response), HttpStatus.OK);
    }
}
