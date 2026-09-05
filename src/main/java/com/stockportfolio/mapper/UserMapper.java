package com.stockportfolio.mapper;

import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.enums.Role;
import com.stockportfolio.entity.User;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper component for transforming {@link User} entities into response DTO objects.
 * <p>
 * Ensures decoupling between JPA entities and REST API response models.
 * </p>
 */
@Component
public class UserMapper {

    /**
     * Maps a {@link User} entity to a {@link UserResponseDTO}.
     *
     * @param user the user database entity
     * @return {@link UserResponseDTO} or {@code null} if input user is null
     */
    public UserResponseDTO toUserResponse(User user) {
        /*
         * Null safety check
         */
        if (user == null) {
            return null;
        }

        /*
         * Extract string role names from enum set
         */
        Set<String> roles = user.getRoles() != null
                ? user.getRoles().stream().map(Role::name).collect(Collectors.toSet())
                : Set.of();

        /*
         * Build clean response DTO
         */
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roles)
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * Maps a {@link User} entity, Access Token, and Refresh Token to an {@link AuthResponseDTO}.
     *
     * @param user the user database entity
     * @param accessToken the generated JWT access token string
     * @param refreshToken the generated JWT refresh token string
     * @param expiresInSeconds token expiration in seconds
     * @return {@link AuthResponseDTO} or {@code null} if input user is null
     */
    public AuthResponseDTO toAuthResponse(User user, String accessToken, String refreshToken, long expiresInSeconds) {
        /*
         * Null safety check
         */
        if (user == null) {
            return null;
        }

        /*
         * Extract string role names from enum set
         */
        Set<String> roles = user.getRoles() != null
                ? user.getRoles().stream().map(Role::name).collect(Collectors.toSet())
                : Set.of();

        /*
         * Build auth response containing tokens and user claims
         */
        return AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresInSeconds)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roles)
                .build();
    }
}
