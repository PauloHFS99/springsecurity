package tech.buildrun.springsecurity.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.RoleNotFoundException;
import tech.buildrun.springsecurity.exceptions.UserAlreadyExistsException;
import tech.buildrun.springsecurity.ports.PasswordEncoderPort;
import tech.buildrun.springsecurity.repository.RoleRepository;
import tech.buildrun.springsecurity.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @InjectMocks
    private UserService userService;

    private Role basicRole;

    @BeforeEach
    void setUp() {
        basicRole = new Role();
        basicRole.setRoleId(2L);
        basicRole.setName("BASIC");
    }

    @Test
    @DisplayName("Should create user successfully when username does not exist")
    void shouldCreateUserSuccessfully() {
        // Arrange
        String username = "newuser";
        String rawPassword = "password123";
        String encodedPassword = "encoded_password_hash";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(roleRepository.findByName("BASIC")).thenReturn(Optional.of(basicRole));
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            return invocation.<User>getArgument(0);
        });

        // Act
        User createdUser = userService.createUser(username, rawPassword);

        // Assert
        assertNotNull(createdUser);
        assertEquals(username, createdUser.getUsername());
        assertEquals(encodedPassword, createdUser.getPassword());
        assertTrue(createdUser.getRoles().contains(basicRole));

        // Verify interactions
        verify(userRepository).findByUsername(username);
        verify(roleRepository).findByName("BASIC");
        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw UserAlreadyExistsException when username exists")
    void shouldThrowUserAlreadyExistsException() {
        // Arrange
        String username = "existinguser";
        User existingUser = new User();
        existingUser.setUsername(username);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.createUser(username, "password123");
        });

        verify(userRepository).findByUsername(username);
        verify(roleRepository, never()).findByName(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("Should throw RoleNotFoundException when BASIC role not found")
    void shouldThrowRoleNotFoundException() {
        // Arrange
        String username = "newuser";
        String rawPassword = "password123";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(roleRepository.findByName("BASIC")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RoleNotFoundException.class, () -> {
            userService.createUser(username, rawPassword);
        });

        verify(userRepository).findByUsername(username);
        verify(roleRepository).findByName("BASIC");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should list all users successfully")
    void shouldListAllUsersSuccessfully() {
        // Arrange
        User user1 = new User();
        user1.setUsername("user1");

        User user2 = new User();
        user2.setUsername("user2");

        when(userRepository.findAll()).thenReturn(java.util.List.of(user1, user2));

        // Act
        var users = userService.listAllUsers();

        // Assert
        assertNotNull(users);
        assertEquals(2, users.size());
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Should encode password using PasswordEncoderPort")
    void shouldEncodePasswordUsingPort() {
        // Arrange
        String rawPassword = "mypassword";
        String encodedPassword = "encoded_hash";

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findByName("BASIC")).thenReturn(Optional.of(basicRole));
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User user = userService.createUser("testuser", rawPassword);

        // Assert
        assertEquals(encodedPassword, user.getPassword());
        verify(passwordEncoder).encode(rawPassword);
    }
}

