package tech.buildrun.springsecurity.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import tech.buildrun.springsecurity.controller.dto.CreateTweetDto;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.UserNotFoundException;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.TweetService;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateTweetUseCase Unit Tests")
class CreateTweetUseCaseTest {

    @Mock
    private TweetService tweetService;

    @Mock
    private LoginService loginService;

    @InjectMocks
    private CreateTweetUseCase createTweetUseCase;

    @Test
    @DisplayName("Should create tweet successfully")
    void shouldCreateTweetSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("testuser");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        user.setRoles(roles);

        CreateTweetDto createTweetDto = new CreateTweetDto("This is my first tweet");

        Tweet createdTweet = new Tweet();
        createdTweet.setTweetId(1L);
        createdTweet.setUser(user);
        createdTweet.setContent("This is my first tweet");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.createTweet(user, "This is my first tweet")).thenReturn(createdTweet);

        // Act
        Tweet result = createTweetUseCase.execute(token, createTweetDto);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getTweetId());
        assertEquals("This is my first tweet", result.getContent());
        assertEquals(user, result.getUser());

        verify(loginService).getUserById(userId);
        verify(tweetService).createTweet(user, "This is my first tweet");
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user does not exist")
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        CreateTweetDto createTweetDto = new CreateTweetDto("Tweet content");

        when(loginService.getUserById(userId))
                .thenThrow(new UserNotFoundException("Usuário não encontrado"));

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            createTweetUseCase.execute(token, createTweetDto);
        });

        verify(loginService).getUserById(userId);
        verify(tweetService, never()).createTweet(any(User.class), anyString());
    }

    @Test
    @DisplayName("Should create tweet with different content")
    void shouldCreateTweetWithDifferentContent() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("anotheruser");

        CreateTweetDto createTweetDto = new CreateTweetDto("Another tweet with different content");

        Tweet createdTweet = new Tweet();
        createdTweet.setTweetId(2L);
        createdTweet.setUser(user);
        createdTweet.setContent("Another tweet with different content");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.createTweet(user, "Another tweet with different content")).thenReturn(createdTweet);

        // Act
        Tweet result = createTweetUseCase.execute(token, createTweetDto);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getTweetId());
        assertEquals("Another tweet with different content", result.getContent());

        verify(loginService).getUserById(userId);
        verify(tweetService).createTweet(user, "Another tweet with different content");
    }

    @Test
    @DisplayName("Should create tweet with empty content")
    void shouldCreateTweetWithEmptyContent() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("testuser");

        CreateTweetDto createTweetDto = new CreateTweetDto("");

        Tweet createdTweet = new Tweet();
        createdTweet.setTweetId(3L);
        createdTweet.setUser(user);
        createdTweet.setContent("");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.createTweet(user, "")).thenReturn(createdTweet);

        // Act
        Tweet result = createTweetUseCase.execute(token, createTweetDto);

        // Assert
        assertNotNull(result);
        assertEquals("", result.getContent());

        verify(loginService).getUserById(userId);
        verify(tweetService).createTweet(user, "");
    }

    @Test
    @DisplayName("Should create multiple tweets sequentially")
    void shouldCreateMultipleTweetsSequentially() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("prolificuser");

        CreateTweetDto tweet1Dto = new CreateTweetDto("First tweet");
        CreateTweetDto tweet2Dto = new CreateTweetDto("Second tweet");

        Tweet tweet1 = new Tweet();
        tweet1.setTweetId(1L);
        tweet1.setUser(user);
        tweet1.setContent("First tweet");

        Tweet tweet2 = new Tweet();
        tweet2.setTweetId(2L);
        tweet2.setUser(user);
        tweet2.setContent("Second tweet");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.createTweet(user, "First tweet")).thenReturn(tweet1);
        when(tweetService.createTweet(user, "Second tweet")).thenReturn(tweet2);

        // Act
        Tweet result1 = createTweetUseCase.execute(token, tweet1Dto);
        Tweet result2 = createTweetUseCase.execute(token, tweet2Dto);

        // Assert
        assertNotNull(result1);
        assertEquals(1L, result1.getTweetId());
        assertNotNull(result2);
        assertEquals(2L, result2.getTweetId());

        verify(loginService, times(2)).getUserById(userId);
        verify(tweetService).createTweet(user, "First tweet");
        verify(tweetService).createTweet(user, "Second tweet");
    }
}



