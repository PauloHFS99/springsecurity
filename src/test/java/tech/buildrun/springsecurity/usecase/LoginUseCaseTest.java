package tech.buildrun.springsecurity.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.buildrun.springsecurity.controller.dto.LoginRequest;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.InvalidCredentialsException;
import tech.buildrun.springsecurity.exceptions.UserNotFoundException;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.TokenService;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginUseCase Unit Tests")
class LoginUseCaseTest {

    @Mock
    private LoginService loginService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private LoginUseCase loginUseCase;

    @Test
    @DisplayName("Should execute login use case successfully")
    void shouldExecuteLoginUseCaseSuccessfully() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("testuser");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        user.setRoles(roles);

        LoginResponse loginResponse = new LoginResponse("jwt_token_value", 300L);

        when(loginService.authenticate(loginRequest)).thenReturn(user);
        when(tokenService.generateToken(user)).thenReturn(loginResponse);

        // Act
        LoginResponse result = loginUseCase.execute(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("jwt_token_value", result.accessToken());
        assertEquals(300L, result.expiresIn());

        verify(loginService).authenticate(loginRequest);
        verify(tokenService).generateToken(user);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when authenticate fails")
    void shouldThrowUserNotFoundExceptionWhenAuthenticateFails() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("nonexistentuser", "password123");

        when(loginService.authenticate(loginRequest))
                .thenThrow(new UserNotFoundException("Usuário não encontrado"));

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            loginUseCase.execute(loginRequest);
        });

        verify(loginService).authenticate(loginRequest);
    }

    @Test
    @DisplayName("Should throw InvalidCredentialsException when password is incorrect")
    void shouldThrowInvalidCredentialsExceptionWhenPasswordIsIncorrect() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("testuser", "wrongpassword");

        when(loginService.authenticate(loginRequest))
                .thenThrow(new InvalidCredentialsException("Usuário ou senha inválido"));

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> {
            loginUseCase.execute(loginRequest);
        });

        verify(loginService).authenticate(loginRequest);
    }

    @Test
    @DisplayName("Should execute login with admin role")
    void shouldExecuteLoginWithAdminRole() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("adminuser", "adminpass");

        User adminUser = new User();
        adminUser.setUserId(UUID.randomUUID());
        adminUser.setUsername("adminuser");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        adminUser.setRoles(roles);

        LoginResponse loginResponse = new LoginResponse("admin_jwt_token", 300L);

        when(loginService.authenticate(loginRequest)).thenReturn(adminUser);
        when(tokenService.generateToken(adminUser)).thenReturn(loginResponse);

        // Act
        LoginResponse result = loginUseCase.execute(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("admin_jwt_token", result.accessToken());
        assertEquals(300L, result.expiresIn());

        verify(loginService).authenticate(loginRequest);
        verify(tokenService).generateToken(adminUser);
    }

    @Test
    @DisplayName("Should generate token after successful authentication")
    void shouldGenerateTokenAfterSuccessfulAuthentication() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("user1", "pass1");

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("user1");

        LoginResponse loginResponse = new LoginResponse("token_123", 300L);

        when(loginService.authenticate(loginRequest)).thenReturn(user);
        when(tokenService.generateToken(user)).thenReturn(loginResponse);

        // Act
        LoginResponse result = loginUseCase.execute(loginRequest);

        // Assert
        assertNotNull(result);
        verify(loginService).authenticate(loginRequest);
        verify(tokenService).generateToken(user);
    }

    @Test
    @DisplayName("Should handle user with multiple roles")
    void shouldHandleUserWithMultipleRoles() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("multiuser", "multipass");

        User multiRoleUser = new User();
        multiRoleUser.setUserId(UUID.randomUUID());
        multiRoleUser.setUsername("multiuser");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        roles.add(basicRole);
        multiRoleUser.setRoles(roles);

        LoginResponse loginResponse = new LoginResponse("multi_role_token", 300L);

        when(loginService.authenticate(loginRequest)).thenReturn(multiRoleUser);
        when(tokenService.generateToken(multiRoleUser)).thenReturn(loginResponse);

        // Act
        LoginResponse result = loginUseCase.execute(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("multi_role_token", result.accessToken());

        verify(loginService).authenticate(loginRequest);
        verify(tokenService).generateToken(multiRoleUser);
    }
}





