package tech.buildrun.springsecurity.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.buildrun.springsecurity.controller.dto.CreateUserDto;
import tech.buildrun.springsecurity.controller.dto.UserResponseDto;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.service.UserService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateUserUseCase Unit Tests")
class CreateUserUseCaseTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private CreateUserUseCase createUserUseCase;

    @Test
    @DisplayName("Should execute use case successfully")
    void shouldExecuteUseCaseSuccessfully() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("user1");
        user.setPassword("password123");

        UserResponseDto dto = new UserResponseDto(user.getUserId(), user.getUsername());
        User expectedUser = new User();
        expectedUser.setUsername("testuser");

        CreateUserDto createUserDto = new CreateUserDto("testuser", "password123");

        when(userService.createUser("testuser", "password123")).thenReturn(expectedUser);

        // Act
        UserResponseDto result = createUserUseCase.execute(createUserDto);

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.username());
        verify(userService).createUser("testuser", "password123");
    }

    @Test
    @DisplayName("Should delegate to UserService with correct parameters")
    void shouldDelegateToUserServiceWithCorrectParameters() {
        // Arrange
        CreateUserDto dto = new CreateUserDto("john", "secure_password");
        User mockUser = new User();

        when(userService.createUser("john", "secure_password")).thenReturn(mockUser);

        // Act
        createUserUseCase.execute(dto);

        // Assert
        verify(userService).createUser("john", "secure_password");
    }
}

