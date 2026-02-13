package tech.buildrun.springsecurity.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.TweetNotFoundException;
import tech.buildrun.springsecurity.exceptions.UnauthorizedTweetDeletionException;
import tech.buildrun.springsecurity.exceptions.UserNotFoundException;
import tech.buildrun.springsecurity.service.AuthorizationService;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.TweetService;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteTweetUseCase Unit Tests")
class DeleteTweetUseCaseTest {

    @Mock
    private TweetService tweetService;

    @Mock
    private AuthorizationService authorizationService;

    @Mock
    private LoginService loginService;

    @InjectMocks
    private DeleteTweetUseCase deleteTweetUseCase;

    @Test
    @DisplayName("Should delete tweet successfully when user is owner")
    void shouldDeleteTweetSuccessfullyWhenUserIsOwner() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();
        Long tweetId = 1L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User owner = new User();
        owner.setUserId(userId);
        owner.setUsername("tweetowner");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        owner.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(tweetId);
        tweet.setUser(owner);
        tweet.setContent("My tweet");

        when(loginService.getUserById(userId)).thenReturn(owner);
        when(tweetService.getTweetById(tweetId)).thenReturn(tweet);
        doNothing().when(authorizationService).validateDeleteTweetPermission(owner, tweet);
        doNothing().when(tweetService).deleteTweet(tweetId);

        // Act
        deleteTweetUseCase.execute(token, tweetId);

        // Assert
        verify(loginService).getUserById(userId);
        verify(tweetService).getTweetById(tweetId);
        verify(authorizationService).validateDeleteTweetPermission(owner, tweet);
        verify(tweetService).deleteTweet(tweetId);
    }

    @Test
    @DisplayName("Should delete tweet successfully when user is admin")
    void shouldDeleteTweetSuccessfullyWhenUserIsAdmin() {
        // Arrange
        UUID adminId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        String tokenName = adminId.toString();
        Long tweetId = 2L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User admin = new User();
        admin.setUserId(adminId);
        admin.setUsername("admin");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(adminRole);
        admin.setRoles(adminRoles);

        User owner = new User();
        owner.setUserId(ownerId);
        owner.setUsername("owner");

        Tweet tweet = new Tweet();
        tweet.setTweetId(tweetId);
        tweet.setUser(owner);
        tweet.setContent("Someone else's tweet");

        when(loginService.getUserById(adminId)).thenReturn(admin);
        when(tweetService.getTweetById(tweetId)).thenReturn(tweet);
        doNothing().when(authorizationService).validateDeleteTweetPermission(admin, tweet);
        doNothing().when(tweetService).deleteTweet(tweetId);

        // Act
        deleteTweetUseCase.execute(token, tweetId);

        // Assert
        verify(loginService).getUserById(adminId);
        verify(tweetService).getTweetById(tweetId);
        verify(authorizationService).validateDeleteTweetPermission(admin, tweet);
        verify(tweetService).deleteTweet(tweetId);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user does not exist")
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();
        Long tweetId = 1L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        when(loginService.getUserById(userId))
                .thenThrow(new UserNotFoundException("Usuário não encontrado"));

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            deleteTweetUseCase.execute(token, tweetId);
        });

        verify(loginService).getUserById(userId);
        verify(tweetService, never()).getTweetById(tweetId);
        verify(authorizationService, never()).validateDeleteTweetPermission(any(User.class), any(Tweet.class));
        verify(tweetService, never()).deleteTweet(tweetId);
    }

    @Test
    @DisplayName("Should throw TweetNotFoundException when tweet does not exist")
    void shouldThrowTweetNotFoundExceptionWhenTweetDoesNotExist() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();
        Long tweetId = 999L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("testuser");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.getTweetById(tweetId))
                .thenThrow(new TweetNotFoundException("Tweet não encontrado"));

        // Act & Assert
        assertThrows(TweetNotFoundException.class, () -> {
            deleteTweetUseCase.execute(token, tweetId);
        });

        verify(loginService).getUserById(userId);
        verify(tweetService).getTweetById(tweetId);
        verify(authorizationService, never()).validateDeleteTweetPermission(any(User.class), any(Tweet.class));
        verify(tweetService, never()).deleteTweet(tweetId);
    }

    @Test
    @DisplayName("Should throw UnauthorizedTweetDeletionException when user is not authorized")
    void shouldThrowUnauthorizedTweetDeletionExceptionWhenUserIsNotAuthorized() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        String tokenName = userId.toString();
        Long tweetId = 1L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("otheruser");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        user.setRoles(roles);

        User owner = new User();
        owner.setUserId(ownerId);
        owner.setUsername("tweetowner");

        Tweet tweet = new Tweet();
        tweet.setTweetId(tweetId);
        tweet.setUser(owner);
        tweet.setContent("Someone else's tweet");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.getTweetById(tweetId)).thenReturn(tweet);
        doThrow(new UnauthorizedTweetDeletionException("Você não tem permissão"))
                .when(authorizationService).validateDeleteTweetPermission(user, tweet);

        // Act & Assert
        assertThrows(UnauthorizedTweetDeletionException.class, () -> {
            deleteTweetUseCase.execute(token, tweetId);
        });

        verify(loginService).getUserById(userId);
        verify(tweetService).getTweetById(tweetId);
        verify(authorizationService).validateDeleteTweetPermission(user, tweet);
        verify(tweetService, never()).deleteTweet(tweetId);
    }

    @Test
    @DisplayName("Should delete tweet with correct delegation order")
    void shouldDeleteTweetWithCorrectDelegationOrder() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String tokenName = userId.toString();
        Long tweetId = 5L;

        JwtAuthenticationToken token = mock(JwtAuthenticationToken.class);
        when(token.getName()).thenReturn(tokenName);

        User user = new User();
        user.setUserId(userId);
        user.setUsername("user");

        Tweet tweet = new Tweet();
        tweet.setTweetId(tweetId);
        tweet.setUser(user);
        tweet.setContent("Test");

        when(loginService.getUserById(userId)).thenReturn(user);
        when(tweetService.getTweetById(tweetId)).thenReturn(tweet);
        doNothing().when(authorizationService).validateDeleteTweetPermission(user, tweet);
        doNothing().when(tweetService).deleteTweet(tweetId);

        // Act
        deleteTweetUseCase.execute(token, tweetId);

        // Assert - Verify order of calls
        InOrder inOrder = inOrder(loginService, tweetService, authorizationService);
        inOrder.verify(loginService).getUserById(userId);
        inOrder.verify(tweetService).getTweetById(tweetId);
        inOrder.verify(authorizationService).validateDeleteTweetPermission(user, tweet);
        inOrder.verify(tweetService).deleteTweet(tweetId);
    }
}






