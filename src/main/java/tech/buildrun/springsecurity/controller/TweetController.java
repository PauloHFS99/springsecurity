package tech.buildrun.springsecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import tech.buildrun.springsecurity.controller.dto.CreateTweetDto;
import tech.buildrun.springsecurity.controller.dto.FeedDto;
import tech.buildrun.springsecurity.usecase.CreateTweetUseCase;
import tech.buildrun.springsecurity.usecase.DeleteTweetUseCase;
import tech.buildrun.springsecurity.usecase.GetFeedUseCase;

@RestController
@Slf4j
public class TweetController {

    private final GetFeedUseCase getFeedUseCase;
    private final CreateTweetUseCase createTweetUseCase;
    private final DeleteTweetUseCase deleteTweetUseCase;

    public TweetController(GetFeedUseCase getFeedUseCase,
                           CreateTweetUseCase createTweetUseCase,
                           DeleteTweetUseCase deleteTweetUseCase) {
        this.getFeedUseCase = getFeedUseCase;
        this.createTweetUseCase = createTweetUseCase;
        this.deleteTweetUseCase = deleteTweetUseCase;
    }

    @GetMapping("/feed")
    public ResponseEntity<FeedDto> feed(@RequestParam(value = "page", defaultValue = "0") int page,
                                        @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        log.info("GET /feed - Recuperando feed: page={}, pageSize={}", page, pageSize);

        var feedDto = getFeedUseCase.execute(page, pageSize);

        return ResponseEntity.ok(feedDto);
    }

    @PostMapping("/tweets")
    public ResponseEntity<Void> createTweet(@RequestBody CreateTweetDto dto,
                                            JwtAuthenticationToken token) {
        log.info("POST /tweets - Criando novo tweet para usuário: {}", token.getName());

        createTweetUseCase.execute(token, dto);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/tweets/{id}")
    public ResponseEntity<Void> deleteTweet(@PathVariable("id") Long tweetId,
                                            JwtAuthenticationToken token) {
        log.info("DELETE /tweets/{} - Deletando tweet do usuário: {}", tweetId, token.getName());

        deleteTweetUseCase.execute(token, tweetId);

        return ResponseEntity.ok().build();
    }
}
