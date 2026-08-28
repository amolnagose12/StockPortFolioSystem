package com.stockportfolio.mapper;

import com.stockportfolio.dto.response.AuthResponseDTO;
import com.stockportfolio.dto.response.UserResponseDTO;
import com.stockportfolio.entity.Role;
import com.stockportfolio.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserMapper Unit Tests")
class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    @DisplayName("Should map User entity to UserResponseDTO correctly")
    void testToUserResponse() {
        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .id(10L)
                .username("gunjan_sharma")
                .email("gunjan.sharma@bridgeit.com")
                .fullName("Gunjan Sharma")
                .roles(Set.of(Role.ROLE_USER))
                .enabled(true)
                .createdAt(now)
                .build();

        UserResponseDTO response = userMapper.toUserResponse(user);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("gunjan_sharma", response.getUsername());
        assertEquals("gunjan.sharma@bridgeit.com", response.getEmail());
        assertEquals("Gunjan Sharma", response.getFullName());
        assertTrue(response.getRoles().contains("ROLE_USER"));
        assertTrue(response.isEnabled());
        assertEquals(now, response.getCreatedAt());
    }

    @Test
    @DisplayName("Should return null UserResponseDTO when User is null")
    void testToUserResponseNull() {
        assertNull(userMapper.toUserResponse(null));
    }

    @Test
    @DisplayName("Should map User entity, Access Token and Refresh Token to AuthResponseDTO correctly")
    void testToAuthResponse() {
        User user = User.builder()
                .id(10L)
                .username("gunjan_sharma")
                .email("gunjan.sharma@bridgeit.com")
                .fullName("Gunjan Sharma")
                .roles(Set.of(Role.ROLE_USER))
                .build();

        AuthResponseDTO response = userMapper.toAuthResponse(user, "test.access.token", "test.refresh.token", 86400L);

        assertNotNull(response);
        assertEquals("test.access.token", response.getAccessToken());
        assertEquals("test.refresh.token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(86400L, response.getExpiresIn());
        assertEquals(10L, response.getUserId());
        assertEquals("gunjan_sharma", response.getUsername());
        assertEquals("gunjan.sharma@bridgeit.com", response.getEmail());
        assertEquals("Gunjan Sharma", response.getFullName());
        assertTrue(response.getRoles().contains("ROLE_USER"));
    }
}
