package tech.buildrun.springsecurity.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.User;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenService Unit Tests")
class TokenServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(jwtEncoder);
    }

    @Test
    @DisplayName("Should encode token using JwtEncoder")
    void shouldEncodeTokenUsingJwtEncoder() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("testuser");

        Role role = new Role();
        role.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        var mockJwt = org.mockito.Mockito.mock(org.springframework.security.oauth2.jwt.Jwt.class);

        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(mockJwt);

        // Act
        LoginResponse response = tokenService.generateToken(user);

        // Assert
        assertNotNull(response);
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    @DisplayName("Should return LoginResponse with expiration time")
    void shouldReturnLoginResponseWithExpirationTime() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("testuser");

        Role role = new Role();
        role.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        var mockJwt = org.mockito.Mockito.mock(org.springframework.security.oauth2.jwt.Jwt.class);

        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(mockJwt);

        // Act
        LoginResponse response = tokenService.generateToken(user);

        // Assert
        assertNotNull(response);
        assertEquals(300L, response.expiresIn());
    }

    @Test
    @DisplayName("Should handle user with multiple roles")
    void shouldHandleUserWithMultipleRoles() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("adminuser");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        roles.add(basicRole);
        user.setRoles(roles);

        var mockJwt = org.mockito.Mockito.mock(org.springframework.security.oauth2.jwt.Jwt.class);

        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(mockJwt);

        // Act
        LoginResponse response = tokenService.generateToken(user);

        // Assert
        assertNotNull(response);
        assertEquals(300L, response.expiresIn());
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }
}











