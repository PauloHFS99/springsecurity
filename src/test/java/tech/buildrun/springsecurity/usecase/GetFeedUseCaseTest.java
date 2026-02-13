package tech.buildrun.springsecurity.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import tech.buildrun.springsecurity.controller.dto.FeedDto;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.repository.TweetRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetFeedUseCase Unit Tests")
class GetFeedUseCaseTest {

    @Mock
    private TweetRepository tweetRepository;

    @InjectMocks
    private GetFeedUseCase getFeedUseCase;

    @Test
    @DisplayName("Should get feed successfully with tweets")
    void shouldGetFeedSuccessfullyWithTweets() {
        // Arrange
        int page = 0;
        int pageSize = 10;

        User user1 = new User();
        user1.setUserId(UUID.randomUUID());
        user1.setUsername("user1");

        User user2 = new User();
        user2.setUserId(UUID.randomUUID());
        user2.setUsername("user2");

        Tweet tweet1 = new Tweet();
        tweet1.setTweetId(1L);
        tweet1.setUser(user1);
        tweet1.setContent("First tweet");
        tweet1.setCreationTimestamp(Instant.now());

        Tweet tweet2 = new Tweet();
        tweet2.setTweetId(2L);
        tweet2.setUser(user2);
        tweet2.setContent("Second tweet");
        tweet2.setCreationTimestamp(Instant.now().minusSeconds(3600));

        List<Tweet> tweets = List.of(tweet1, tweet2);
        Page<Tweet> tweetPage = new PageImpl<>(tweets, PageRequest.of(page, pageSize), 2);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.feedItens().size());
        assertEquals(0, result.page());
        assertEquals(10, result.pageSize());
        assertEquals(1, result.totalPages());
        assertEquals(2L, result.totalElements());

        verify(tweetRepository).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    @DisplayName("Should get empty feed")
    void shouldGetEmptyFeed() {
        // Arrange
        int page = 0;
        int pageSize = 10;

        List<Tweet> emptyTweets = List.of();
        Page<Tweet> tweetPage = new PageImpl<>(emptyTweets, PageRequest.of(page, pageSize), 0);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.feedItens().size());
        assertEquals(0, result.page());
        assertEquals(10, result.pageSize());
        assertEquals(0, result.totalPages());
        assertEquals(0L, result.totalElements());

        verify(tweetRepository).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    @DisplayName("Should get feed with pagination")
    void shouldGetFeedWithPagination() {
        // Arrange
        int page = 1;
        int pageSize = 5;

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("user");

        Tweet tweet1 = new Tweet();
        tweet1.setTweetId(6L);
        tweet1.setUser(user);
        tweet1.setContent("Tweet 6");

        Tweet tweet2 = new Tweet();
        tweet2.setTweetId(7L);
        tweet2.setUser(user);
        tweet2.setContent("Tweet 7");

        List<Tweet> tweets = List.of(tweet1, tweet2);
        Page<Tweet> tweetPage = new PageImpl<>(tweets, PageRequest.of(page, pageSize), 12);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.feedItens().size());
        assertEquals(1, result.page());
        assertEquals(5, result.pageSize());
        assertEquals(3, result.totalPages());
        assertEquals(12L, result.totalElements());

        verify(tweetRepository).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    @DisplayName("Should get feed for second page")
    void shouldGetFeedForSecondPage() {
        // Arrange
        int page = 2;
        int pageSize = 10;

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("user");

        Tweet tweet = new Tweet();
        tweet.setTweetId(21L);
        tweet.setUser(user);
        tweet.setContent("Tweet 21");

        List<Tweet> tweets = List.of(tweet);
        Page<Tweet> tweetPage = new PageImpl<>(tweets, PageRequest.of(page, pageSize), 21);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.feedItens().size());
        assertEquals(2, result.page());
        assertEquals(10, result.pageSize());
        assertEquals(3, result.totalPages());
        assertEquals(21L, result.totalElements());

        verify(tweetRepository).findAll(any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    @DisplayName("Should get feed with correct tweet information")
    void shouldGetFeedWithCorrectTweetInformation() {
        // Arrange
        int page = 0;
        int pageSize = 10;

        User user = new User();
        user.setUserId(UUID.randomUUID());
        user.setUsername("testuser");

        Tweet tweet = new Tweet();
        tweet.setTweetId(1L);
        tweet.setUser(user);
        tweet.setContent("Test content");

        List<Tweet> tweets = List.of(tweet);
        Page<Tweet> tweetPage = new PageImpl<>(tweets, PageRequest.of(page, pageSize), 1);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.feedItens().size());

        var feedItem = result.feedItens().get(0);
        assertEquals(1L, feedItem.tweetId());
        assertEquals("Test content", feedItem.content());
        assertEquals("testuser", feedItem.username());
    }

    @Test
    @DisplayName("Should get feed with large page size")
    void shouldGetFeedWithLargePageSize() {
        // Arrange
        int page = 0;
        int pageSize = 100;

        List<Tweet> tweets = new java.util.ArrayList<>();
        for (int i = 0; i < 100; i++) {
            User user = new User();
            user.setUserId(UUID.randomUUID());
            user.setUsername("user" + i);

            Tweet tweet = new Tweet();
            tweet.setTweetId((long) i);
            tweet.setUser(user);
            tweet.setContent("Tweet " + i);
            tweets.add(tweet);
        }

        Page<Tweet> tweetPage = new PageImpl<>(tweets, PageRequest.of(page, pageSize), 100);

        when(tweetRepository.findAll(any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(tweetPage);

        // Act
        FeedDto result = getFeedUseCase.execute(page, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(100, result.feedItens().size());
        assertEquals(0, result.page());
        assertEquals(100, result.pageSize());
        assertEquals(1, result.totalPages());
        assertEquals(100L, result.totalElements());
    }
}







