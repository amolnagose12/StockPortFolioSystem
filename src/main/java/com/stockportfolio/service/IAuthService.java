package com.stockportfolio.service;

import com.stockportfolio.dto.request.LoginRequestDTO;
import com.stockportfolio.dto.request.RefreshTokenRequestDTO;
import com.stockportfolio.dto.request.RegisterRequestDTO;
import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;

/**
 * Service contract for user authentication, registration, token refresh, and profile workflows (US1, US2).
 */
public interface IAuthService {

    /**
     * Registers a new user account with validation and password encryption (US1).
     *
     * @param request {@link RegisterRequestDTO} containing user registration fields
     * @return saved {@link UserResponseDTO} without security tokens
     */
    UserResponseDTO register(RegisterRequestDTO request);

    /**
     * Authenticates user credentials and issues Access and Refresh tokens (US2).
     *
     * @param request {@link LoginRequestDTO} containing username/email and password
     * @return {@link AuthResponseDTO} containing tokens and user details
     */
    AuthResponseDTO login(LoginRequestDTO request);

    /**
     * Refreshes expired Access Tokens using a valid Refresh Token.
     *
     * @param request {@link RefreshTokenRequestDTO} with the refresh token
     * @return new {@link AuthResponseDTO} with updated tokens
     */
    AuthResponseDTO refreshToken(RefreshTokenRequestDTO request);

    /**
     * Retrieves the profile details of the currently authenticated user.
     *
     * @param username user's username
     * @return {@link UserResponseDTO}
     */
    UserResponseDTO getCurrentUser(String username);
}
