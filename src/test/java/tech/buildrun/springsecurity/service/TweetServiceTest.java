package tech.buildrun.springsecurity.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.TweetNotFoundException;
import tech.buildrun.springsecurity.repository.TweetRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TweetService Unit Tests")
class TweetServiceTest {

    @Mock
    private TweetRepository tweetRepository;

    @InjectMocks
    private TweetService tweetService;

    @Test
    @DisplayName("Should create tweet successfully")
    void shouldCreateTweetSuccessfully() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("testuser");

        String content = "This is a test tweet";

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(user);
        tweet.setContent(content);

        when(tweetRepository.save(any(Tweet.class))).thenReturn(tweet);

        // Act
        Tweet result = tweetService.createTweet(user, content);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getTweetId());
        assertEquals(user, result.getUser());
        assertEquals(content, result.getContent());
        verify(tweetRepository).save(any(Tweet.class));
    }

    @Test
    @DisplayName("Should create tweet with different content")
    void shouldCreateTweetWithDifferentContent() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("anotheruser");

        String content = "Another tweet content with more text";

        Tweet tweet = new Tweet();
        tweet.setTweetId(2L);
        tweet.setUser(user);
        tweet.setContent(content);

        when(tweetRepository.save(any(Tweet.class))).thenReturn(tweet);

        // Act
        Tweet result = tweetService.createTweet(user, content);

        // Assert
        assertNotNull(result);
        assertEquals(content, result.getContent());
        assertEquals(user.getUsername(), result.getUser().getUsername());
        verify(tweetRepository).save(any(Tweet.class));
    }

    @Test
    @DisplayName("Should get tweet by ID successfully")
    void shouldGetTweetByIdSuccessfully() {
        // Arrange
        Long tweetId = 1L;
        Tweet tweet = new Tweet();
        tweet.setTweetId(tweetId);
        tweet.setContent("Test tweet");

        when(tweetRepository.findById(tweetId)).thenReturn(Optional.of(tweet));

        // Act
        Tweet result = tweetService.getTweetById(tweetId);

        // Assert
        assertNotNull(result);
        assertEquals(tweetId, result.getTweetId());
        assertEquals("Test tweet", result.getContent());
        verify(tweetRepository).findById(tweetId);
    }

    @Test
    @DisplayName("Should throw TweetNotFoundException when tweet does not exist")
    void shouldThrowTweetNotFoundExceptionWhenTweetDoesNotExist() {
        // Arrange
        Long tweetId = 999L;

        when(tweetRepository.findById(tweetId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(TweetNotFoundException.class, () -> {
            tweetService.getTweetById(tweetId);
        });

        verify(tweetRepository).findById(tweetId);
    }

    @Test
    @DisplayName("Should delete tweet successfully")
    void shouldDeleteTweetSuccessfully() {
        // Arrange
        Long tweetId = 1L;

        when(tweetRepository.existsById(tweetId)).thenReturn(true);

        // Act
        tweetService.deleteTweet(tweetId);

        // Assert
        verify(tweetRepository).existsById(tweetId);
        verify(tweetRepository).deleteById(tweetId);
    }

    @Test
    @DisplayName("Should throw TweetNotFoundException when deleting non-existent tweet")
    void shouldThrowTweetNotFoundExceptionWhenDeletingNonExistentTweet() {
        // Arrange
        Long tweetId = 999L;

        when(tweetRepository.existsById(tweetId)).thenReturn(false);

        // Act & Assert
        assertThrows(TweetNotFoundException.class, () -> {
            tweetService.deleteTweet(tweetId);
        });

        verify(tweetRepository).existsById(tweetId);
        verify(tweetRepository, never()).deleteById(tweetId);
    }

    @Test
    @DisplayName("Should create tweet with empty user roles")
    void shouldCreateTweetWithEmptyUserRoles() {
        // Arrange
        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("userwithoutroles");

        String content = "Tweet from user without roles";

        Tweet tweet = new Tweet();
        tweet.setTweetId(3L);
        tweet.setUser(user);
        tweet.setContent(content);

        when(tweetRepository.save(any(Tweet.class))).thenReturn(tweet);

        // Act
        Tweet result = tweetService.createTweet(user, content);

        // Assert
        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals(content, result.getContent());
        verify(tweetRepository).save(any(Tweet.class));
    }
}

