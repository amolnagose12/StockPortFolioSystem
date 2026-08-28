package com.stockportfolio.service;

import com.stockportfolio.config.JwtTokenProvider;
import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.entity.Role;
import com.stockportfolio.entity.User;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.mapper.UserMapper;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.validation.UserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing user registration and authentication workflows.
 * <p>
 * Handles business logic for:
 * <ul>
 *   <li><b>US1: Registration</b> - Validates credentials, encrypts passwords with BCrypt, assigns default roles.</li>
 *   <li><b>US2: Login</b> - Authenticates by username/email, sets SecurityContext, issues JWT Access and Refresh tokens.</li>
 *   <li><b>Token Refresh</b> - Validates refresh tokens and generates new token pairs.</li>
 *   <li><b>User Profile</b> - Fetches user details by username.</li>
 * </ul>
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserValidator userValidator;
    private final UserMapper userMapper;

    /**
     * Registers a new user account.
     * <p>
     * Performs validations via {@link UserValidator}, encrypts the password with BCrypt,
     * persists the {@link User} entity with {@link Role#ROLE_USER}, and returns mapped response.
     * </p>
     *
     * @param request the registration request DTO
     * @return the saved user details as {@link UserResponseDTO}
     */
    @Override
    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        log.info("Attempting to register user with username: {} and email: {}", request.getUsername(), request.getEmail());

        // 1. Perform validations using UserValidator from the validation package
        userValidator.validateRegistration(request);

        // 2. Encrypt password using BCrypt
        String encryptedPassword = passwordEncoder.encode(request.getPassword());

        // 3. Build and persist user entity
        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(encryptedPassword)
                .fullName(request.getFullName().trim())
                .roles(new HashSet<>(Collections.singletonList(Role.ROLE_USER)))
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully. Assigned ID: {}, Username: {}", savedUser.getId(), savedUser.getUsername());

        // 4. Return mapped response DTO (no tokens generated during registration)
        return userMapper.toUserResponse(savedUser);
    }

    /**
     * Authenticates a user by username or email and generates JWT tokens.
     * <p>
     * Steps:
     * <ol>
     *   <li>Finds user entity by username or email using Java 8 {@link Optional}.</li>
     *   <li>Verifies raw password against the BCrypt hash.</li>
     *   <li>Verifies account status is enabled.</li>
     *   <li>Establishes Spring Security authentication in {@link SecurityContextHolder}.</li>
     *   <li>Issues both Access Token and Refresh Token.</li>
     * </ol>
     * </p>
     *
     * @param request the login credentials
     * @return {@link AuthResponseDTO} containing both Access and Refresh tokens
     * @throws BadCredentialsException if user not found, password mismatches, or account disabled
     */
    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        String identifier = request.getUsernameOrEmail() != null ? request.getUsernameOrEmail().trim() : "";
        log.info("Attempting to authenticate user: {}", identifier);

        // 1. Fetch user entity using Java 8 Optional (by username or email)
        User user = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier.toLowerCase()))
                .orElseThrow(() -> {
                    log.warn("Authentication failed: User not found with identifier: {}", identifier);
                    return new BadCredentialsException("Invalid username or password");
                });

        // 2. Verify password with BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Authentication failed: Password mismatch for user: {}", user.getUsername());
            throw new BadCredentialsException("Invalid username or password");
        }

        // 3. Verify user is enabled
        if (!user.isEnabled()) {
            log.warn("Authentication failed: User account is disabled: {}", user.getUsername());
            throw new BadCredentialsException("User account is disabled");
        }

        // 4. Build Spring Security Authentication context
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .collect(Collectors.toList());

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 5. Generate Access Token & Refresh Token on login
        List<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toList());
        String accessToken = tokenProvider.generateAccessTokenFromUsername(user.getUsername(), roles);
        String refreshToken = tokenProvider.generateRefreshTokenFromUsername(user.getUsername());
        log.info("User authenticated successfully: {}. Generated access & refresh tokens.", user.getUsername());

        return userMapper.toAuthResponse(user, accessToken, refreshToken, tokenProvider.getAccessTokenExpirationMs() / 1000);
    }

    /**
     * Validates a refresh token and generates a new pair of Access Token and Refresh Token.
     *
     * @param request the request containing the refresh token
     * @return new {@link AuthResponseDTO} with fresh tokens
     * @throws BadRequestException if the refresh token is invalid or expired
     * @throws ResourceNotFoundException if user associated with token does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO refreshToken(RefreshTokenRequestDTO request) {
        log.info("Attempting to refresh access token using provided refresh token");

        if (!tokenProvider.validateToken(request.getRefreshToken())) {
            log.warn("Refresh token validation failed: invalid or expired token");
            throw new BadRequestException("Invalid or expired refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(request.getRefreshToken());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        List<String> roles = user.getRoles().stream()
                .map(Role::name)
                .collect(Collectors.toList());

        String newAccessToken = tokenProvider.generateAccessTokenFromUsername(user.getUsername(), roles);
        String newRefreshToken = tokenProvider.generateRefreshTokenFromUsername(user.getUsername());
        log.info("Successfully refreshed tokens for user: {}", user.getUsername());

        return userMapper.toAuthResponse(user, newAccessToken, newRefreshToken, tokenProvider.getAccessTokenExpirationMs() / 1000);
    }

    /**
     * Fetches user profile by username.
     *
     * @param username the username to look up
     * @return {@link UserResponseDTO}
     * @throws ResourceNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return userMapper.toUserResponse(user);
    }
}
