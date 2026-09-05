package com.stockportfolio.service.impl;

import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.enums.Role;
import com.stockportfolio.entity.User;
import com.stockportfolio.exception.BadRequestException;
import com.stockportfolio.exception.ResourceNotFoundException;
import com.stockportfolio.mapper.UserMapper;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.service.IAuthService;
import com.stockportfolio.util.JwtTokenProvider;
import com.stockportfolio.util.MessageUtil;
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
 * Uses {@link MessageUtil} for dynamic response and exception message resolution.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserValidator userValidator;
    private final UserMapper userMapper;
    private final MessageUtil messageUtil;

    /**
     * Registers a new user account (US1).
     * <p>
     * <b>Step-by-step logic:</b>
     * <ol>
     *   <li>Validates format and business rules via {@link UserValidator} (email format, password complexity, uniqueness of username and email).</li>
     *   <li>Encrypts plaintext password using one-way BCrypt hashing algorithm.</li>
     *   <li>Builds {@link User} entity with default role {@link Role#ROLE_USER} and active status.</li>
     *   <li>Persists entity to MySQL/H2 database.</li>
     *   <li>Transforms saved entity to {@link UserResponseDTO} (no tokens returned on registration).</li>
     * </ol>
     * </p>
     *
     * @param request the registration request DTO
     * @return the saved user details as {@link UserResponseDTO}
     */
    @Override
    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        log.info("Attempting to register user with username: {} and email: {}", request.getUsername(), request.getEmail());

        /*
         * 1. Validate registration inputs:
         *    - Checks email format (RFC 5322)
         *    - Checks password policy (length >= 8, uppercase, lowercase, numbers, special characters)
         *    - Checks uniqueness in database (throws DuplicateResourceException if taken)
         */
        userValidator.validateRegistration(request);

        /*
         * 2. Hash plaintext password using BCrypt password encoder
         */
        String encryptedPassword = passwordEncoder.encode(request.getPassword());

        /*
         * 3. Construct user domain entity with default role ROLE_USER
         */
        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(encryptedPassword)
                .fullName(request.getFullName().trim())
                .roles(new HashSet<>(Collections.singletonList(Role.ROLE_USER)))
                .enabled(true)
                .build();

        /*
         * 4. Save user to database
         */
        User savedUser = userRepository.save(user);
        log.info("User registered successfully. Assigned ID: {}, Username: {}", savedUser.getId(), savedUser.getUsername());

        /*
         * 5. Map entity to UserResponseDTO (clean response without exposing sensitive fields or generating tokens)
         */
        return userMapper.toUserResponse(savedUser);
    }

    /**
     * Authenticates a user by username or email and generates JWT tokens (US2).
     * <p>
     * <b>Step-by-step logic:</b>
     * <ol>
     *   <li>Queries user entity by username or email using Java 8 {@link Optional#or(java.util.function.Supplier)}.</li>
     *   <li>Verifies raw password against the BCrypt hash using {@link PasswordEncoder#matches(CharSequence, String)}.</li>
     *   <li>Verifies account status is active and enabled.</li>
     *   <li>Constructs Spring Security {@link UserDetails} and populates {@link SecurityContextHolder}.</li>
     *   <li>Generates short-lived Access Token (24h) and long-lived Refresh Token (7d).</li>
     *   <li>Returns {@link AuthResponseDTO} with tokens and user identity metadata.</li>
     * </ol>
     * </p>
     *
     * @param request the login credentials (username/email and password)
     * @return {@link AuthResponseDTO} containing both Access and Refresh tokens
     * @throws BadCredentialsException if user not found, password mismatches, or account disabled
     */
    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        String identifier = request.getUsernameOrEmail() != null ? request.getUsernameOrEmail().trim() : "";
        log.info("Attempting to authenticate user: {}", identifier);

        /*
         * 1. Query database for user by username or email using Java 8 Optional chain
         */
        User user = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier.toLowerCase()))
                .orElseThrow(() -> {
                    log.warn("Authentication failed: User not found with identifier: {}", identifier);
                    return new BadCredentialsException(messageUtil.getMessage("auth.bad.credentials"));
                });

        /*
         * 2. Verify password match against BCrypt salted hash
         */
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Authentication failed: Password mismatch for user: {}", user.getUsername());
            throw new BadCredentialsException(messageUtil.getMessage("auth.bad.credentials"));
        }

        /*
         * 3. Confirm that the account is enabled
         */
        if (!user.isEnabled()) {
            log.warn("Authentication failed: User account is disabled: {}", user.getUsername());
            throw new BadCredentialsException(messageUtil.getMessage("auth.account.disabled"));
        }

        /*
         * 4. Build Spring Security Authentication context with user roles and authorities
         */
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

        /*
         * 5. Generate both Access Token and Refresh Token upon successful login
         */
        List<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toList());
        String accessToken = tokenProvider.generateAccessTokenFromUsername(user.getUsername(), roles);
        String refreshToken = tokenProvider.generateRefreshTokenFromUsername(user.getUsername());
        log.info("User authenticated successfully: {}. Generated access & refresh tokens.", user.getUsername());

        /*
         * 6. Map and return final AuthResponseDTO
         */
        return userMapper.toAuthResponse(user, accessToken, refreshToken, tokenProvider.getAccessTokenExpirationMs() / 1000);
    }

    /**
     * Validates a refresh token and generates a new pair of Access Token and Refresh Token.
     * <p>
     * <b>Step-by-step logic:</b>
     * <ol>
     *   <li>Validates the cryptographic signature and expiration of the refresh token.</li>
     *   <li>Extracts the subject username from the token claims.</li>
     *   <li>Pulls the user entity and their active roles from the database.</li>
     *   <li>Generates new Access Token and Refresh Token.</li>
     * </ol>
     * </p>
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

        /*
         * 1. Validate refresh token structure and signature
         */
        if (!tokenProvider.validateToken(request.getRefreshToken())) {
            log.warn("Refresh token validation failed: invalid or expired token");
            throw new BadRequestException(messageUtil.getMessage("auth.refresh.token.invalid"));
        }

        /*
         * 2. Extract username from token payload and look up user
         */
        String username = tokenProvider.getUsernameFromToken(request.getRefreshToken());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(messageUtil.getMessage("auth.user.not.found", username)));

        /*
         * 3. Issue fresh Access Token and Refresh Token pair
         */
        List<String> roles = user.getRoles().stream()
                .map(Role::name)
                .collect(Collectors.toList());

        String newAccessToken = tokenProvider.generateAccessTokenFromUsername(user.getUsername(), roles);
        String newRefreshToken = tokenProvider.generateRefreshTokenFromUsername(user.getUsername());
        log.info("Successfully refreshed tokens for user: {}", user.getUsername());

        return userMapper.toAuthResponse(user, newAccessToken, newRefreshToken, tokenProvider.getAccessTokenExpirationMs() / 1000);
    }

    /**
     * Fetches the user profile by username.
     *
     * @param username the username to look up
     * @return {@link UserResponseDTO}
     * @throws ResourceNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(String username) {
        /*
         * Query database for user profile and map to response DTO.
         */
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(messageUtil.getMessage("auth.user.not.found.username", username)));
        return userMapper.toUserResponse(user);
    }
}
