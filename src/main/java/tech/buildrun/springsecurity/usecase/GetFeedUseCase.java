package tech.buildrun.springsecurity.usecase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.controller.dto.FeedDto;
import tech.buildrun.springsecurity.controller.dto.FeedItemDto;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.repository.TweetRepository;

@Component
@Slf4j
public class GetFeedUseCase {

    private final TweetRepository tweetRepository;

    public GetFeedUseCase(TweetRepository tweetRepository) {
        this.tweetRepository = tweetRepository;
    }

    public FeedDto execute(int page, int pageSize) {
        log.info("Iniciando GetFeedUseCase: page={}, pageSize={}", page, pageSize);

        Page<Tweet> tweets = tweetRepository.findAll(
                PageRequest.of(page, pageSize, Sort.Direction.DESC, "creationTimestamp")
        );

        var feedItems = tweets.map(tweet ->
                new FeedItemDto(
                        tweet.getTweetId(),
                        tweet.getContent(),
                        tweet.getUser().getUsername())
        ).toList();

        var feedDto = new FeedDto(
                feedItems,
                page,
                pageSize,
                tweets.getTotalPages(),
                tweets.getTotalElements()
        );

        log.info("GetFeedUseCase completado: retornando {} tweets", feedItems.size());
        return feedDto;
    }
}


