package tech.buildrun.springsecurity.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.UnauthorizedTweetDeletionException;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthorizationService Unit Tests")
class AuthorizationServiceTest {

    @InjectMocks
    private AuthorizationService authorizationService;

    @Test
    @DisplayName("Should allow tweet deletion when user is owner")
    void shouldAllowTweetDeletionWhenUserIsOwner() {
        // Arrange
        UUID userId = UUID.randomUUID();

        User owner = new User();
        owner.setUserId(userId);
        owner.setUsername("tweetowner");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        owner.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(owner);
        tweet.setContent("My tweet");

        // Act
        boolean canDelete = authorizationService.canDeleteTweet(owner, tweet);

        // Assert
        assertTrue(canDelete);
    }

    @Test
    @DisplayName("Should allow tweet deletion when user is admin")
    void shouldAllowTweetDeletionWhenUserIsAdmin() {
        // Arrange
        User admin = new User();
        admin.setUserId(UUID.randomUUID());
        admin.setUsername("admin");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(adminRole);
        admin.setRoles(adminRoles);

        User tweeter = new User();
        tweeter.setUserId(UUID.randomUUID());
        tweeter.setUsername("tweeter");

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(tweeter);
        tweet.setContent("Someone else's tweet");

        // Act
        boolean canDelete = authorizationService.canDeleteTweet(admin, tweet);

        // Assert
        assertTrue(canDelete);
    }

    @Test
    @DisplayName("Should not allow tweet deletion when user is neither owner nor admin")
    void shouldNotAllowTweetDeletionWhenUserIsNeitherOwnerNorAdmin() {
        // Arrange
        User owner = new User();
        owner.setUserId(UUID.randomUUID());
        owner.setUsername("tweetowner");

        User otherUser = new User();
        otherUser.setUserId(UUID.randomUUID());
        otherUser.setUsername("otheruser");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        otherUser.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(owner);
        tweet.setContent("Someone else's tweet");

        // Act
        boolean canDelete = authorizationService.canDeleteTweet(otherUser, tweet);

        // Assert
        assertFalse(canDelete);
    }

    @Test
    @DisplayName("Should validate delete tweet permission and throw exception when unauthorized")
    void shouldThrowExceptionWhenValidatingUnauthorizedDeletion() {
        // Arrange
        User owner = new User();
        owner.setUserId(UUID.randomUUID());
        owner.setUsername("tweetowner");

        User otherUser = new User();
        otherUser.setUserId(UUID.randomUUID());
        otherUser.setUsername("otheruser");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        otherUser.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(owner);
        tweet.setContent("Someone else's tweet");

        // Act & Assert
        assertThrows(UnauthorizedTweetDeletionException.class, () -> {
            authorizationService.validateDeleteTweetPermission(otherUser, tweet);
        });
    }

    @Test
    @DisplayName("Should allow deletion validation when user is owner")
    void shouldAllowDeletionValidationWhenUserIsOwner() {
        // Arrange
        UUID userId = UUID.randomUUID();

        User owner = new User();
        owner.setUserId(userId);
        owner.setUsername("tweetowner");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        owner.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(owner);
        tweet.setContent("My tweet");

        // Act & Assert
        assertDoesNotThrow(() -> {
            authorizationService.validateDeleteTweetPermission(owner, tweet);
        });
    }

    @Test
    @DisplayName("Should allow deletion validation when user is admin")
    void shouldAllowDeletionValidationWhenUserIsAdmin() {
        // Arrange
        User admin = new User();
        admin.setUserId(UUID.randomUUID());
        admin.setUsername("admin");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(adminRole);
        admin.setRoles(adminRoles);

        User tweeter = new User();
        tweeter.setUserId(UUID.randomUUID());
        tweeter.setUsername("tweeter");

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(tweeter);
        tweet.setContent("Someone else's tweet");

        // Act & Assert
        assertDoesNotThrow(() -> {
            authorizationService.validateDeleteTweetPermission(admin, tweet);
        });
    }

    @Test
    @DisplayName("Should allow deletion when user is both owner and has basic role")
    void shouldAllowDeletionWhenUserIsOwnerWithBasicRole() {
        // Arrange
        UUID userId = UUID.randomUUID();

        User owner = new User();
        owner.setUserId(userId);
        owner.setUsername("tweetowner");

        Role basicRole = new Role();
        basicRole.setName("BASIC");
        Set<Role> roles = new HashSet<>();
        roles.add(basicRole);
        owner.setRoles(roles);

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(owner);
        tweet.setContent("My tweet");

        // Act
        boolean canDelete = authorizationService.canDeleteTweet(owner, tweet);

        // Assert
        assertTrue(canDelete);
    }

    @Test
    @DisplayName("Should handle case insensitive admin role comparison")
    void shouldHandleCaseInsensitiveAdminRoleComparison() {
        // Arrange
        User admin = new User();
        admin.setUserId(UUID.randomUUID());
        admin.setUsername("admin");

        Role adminRole = new Role();
        adminRole.setName("admin"); // lowercase
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        admin.setRoles(roles);

        User tweeter = new User();
        tweeter.setUserId(UUID.randomUUID());
        tweeter.setUsername("tweeter");

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(tweeter);
        tweet.setContent("Someone else's tweet");

        // Act
        boolean canDelete = authorizationService.canDeleteTweet(admin, tweet);

        // Assert
        assertTrue(canDelete);
    }
}










