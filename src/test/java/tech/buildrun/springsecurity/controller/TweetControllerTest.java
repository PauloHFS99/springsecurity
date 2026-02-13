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
import tech.buildrun.springsecurity.controller.dto.FeedDto;
import tech.buildrun.springsecurity.controller.dto.FeedItemDto;
import tech.buildrun.springsecurity.usecase.CreateTweetUseCase;
import tech.buildrun.springsecurity.usecase.DeleteTweetUseCase;
import tech.buildrun.springsecurity.usecase.GetFeedUseCase;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TweetController Integration Tests")
class TweetControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GetFeedUseCase getFeedUseCase;

    @Mock
    private CreateTweetUseCase createTweetUseCase;

    @Mock
    private DeleteTweetUseCase deleteTweetUseCase;

    @BeforeEach
    void setUp() {
        var controller = new TweetController(getFeedUseCase, createTweetUseCase, deleteTweetUseCase);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("Should get feed successfully and return 200 OK")
    void shouldGetFeedSuccessfullyAndReturn200() throws Exception {
        // Arrange
        FeedItemDto item1 = new FeedItemDto(1L, "First tweet", "user1");
        FeedItemDto item2 = new FeedItemDto(2L, "Second tweet", "user2");

        FeedDto feedDto = new FeedDto(List.of(item1, item2), 0, 10, 1, 2);

        when(getFeedUseCase.execute(0, 10)).thenReturn(feedDto);

        // Act & Assert
        mockMvc.perform(get("/feed")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedItens", hasSize(2)))
                .andExpect(jsonPath("$.feedItens[0].content").value("First tweet"))
                .andExpect(jsonPath("$.feedItens[0].username").value("user1"))
                .andExpect(jsonPath("$.feedItens[1].content").value("Second tweet"))
                .andExpect(jsonPath("$.feedItens[1].username").value("user2"));
    }

    @Test
    @DisplayName("Should get empty feed successfully")
    void shouldGetEmptyFeedSuccessfully() throws Exception {
        // Arrange
        FeedDto emptyFeedDto = new FeedDto(List.of(), 0, 10, 0, 0);

        when(getFeedUseCase.execute(0, 10)).thenReturn(emptyFeedDto);

        // Act & Assert
        mockMvc.perform(get("/feed")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedItens", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Should get feed with custom page and pageSize")
    void shouldGetFeedWithCustomPageAndPageSize() throws Exception {
        // Arrange
        FeedItemDto item = new FeedItemDto(1L, "Tweet", "user");

        FeedDto feedDto = new FeedDto(List.of(item), 1, 5, 2, 7);

        when(getFeedUseCase.execute(1, 5)).thenReturn(feedDto);

        // Act & Assert
        mockMvc.perform(get("/feed")
                .param("page", "1")
                .param("pageSize", "5")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @DisplayName("Should return content type application/json for feed")
    void shouldReturnContentTypeApplicationJsonForFeed() throws Exception {
        // Arrange
        FeedDto feedDto = new FeedDto(List.of(), 0, 10, 0, 0);

        when(getFeedUseCase.execute(0, 10)).thenReturn(feedDto);

        // Act & Assert
        mockMvc.perform(get("/feed")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Should return feed with large number of tweets")
    void shouldReturnFeedWithLargeNumberOfTweets() throws Exception {
        // Arrange
        List<FeedItemDto> tweets = new java.util.ArrayList<>();
        for (int i = 0; i < 50; i++) {
            tweets.add(new FeedItemDto((long) i, "Tweet " + i, "user" + i));
        }

        FeedDto feedDto = new FeedDto(tweets, 0, 50, 1, 50);

        when(getFeedUseCase.execute(0, 50)).thenReturn(feedDto);

        // Act & Assert
        mockMvc.perform(get("/feed")
                .param("page", "0")
                .param("pageSize", "50")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedItens", hasSize(50)))
                .andExpect(jsonPath("$.totalElements").value(50));
    }
}













