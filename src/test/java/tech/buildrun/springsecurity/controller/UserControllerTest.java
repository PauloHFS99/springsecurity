package tech.buildrun.springsecurity.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tech.buildrun.springsecurity.controller.dto.CreateUserDto;
import tech.buildrun.springsecurity.controller.dto.UserResponseDto;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.usecase.CreateUserUseCase;
import tech.buildrun.springsecurity.service.UserService;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController Integration Tests")
class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private UserService userService;

    @BeforeEach
    void setUp() {

        var controller = new UserController(createUserUseCase, userService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("Should create user and return 201 CREATED")
    void shouldCreateUserAndReturn201() throws Exception {
        // Arrange
        User createdUser = new User();
        UUID userId = UUID.randomUUID();
        createdUser.setUserId(userId);
        createdUser.setUsername("newuser");

        UserResponseDto responseDto = new UserResponseDto(createdUser.getUserId(), createdUser.getUsername());

        when(createUserUseCase.execute(any(CreateUserDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"newuser\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("newuser"));
    }

    @Test
    @DisplayName("Should list users and return 200 OK")
    void shouldListUsersAndReturn200() throws Exception {
        // Arrange
        User user1 = new User();
        user1.setUserId(UUID.randomUUID());
        user1.setUsername("user1");

        User user2 = new User();
        user2.setUserId(UUID.randomUUID());
        user2.setUsername("user2");

        List<User> users = List.of(user1, user2);
        List<UserResponseDto> usersDTO = users.stream()
                .map(user -> new UserResponseDto(user.getUserId(), user.getUsername()))
                .toList();

        when(userService.listAllUsers()).thenReturn(usersDTO);

        // Act & Assert
        mockMvc.perform(get("/users")
                .header("Authorization", "Bearer valid_jwt_token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].username").value("user1"))
                .andExpect(jsonPath("$[1].username").value("user2"));
    }
}
