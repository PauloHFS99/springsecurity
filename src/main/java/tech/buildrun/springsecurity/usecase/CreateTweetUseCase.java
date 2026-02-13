package tech.buildrun.springsecurity.usecase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.controller.dto.CreateTweetDto;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.TweetService;

import java.util.UUID;

@Component
@Slf4j
public class CreateTweetUseCase {

    private final TweetService tweetService;
    private final LoginService loginService;

    public CreateTweetUseCase(TweetService tweetService, LoginService loginService) {
        this.loginService = loginService;
        this.tweetService = tweetService;
    }

    public Tweet execute(JwtAuthenticationToken token, CreateTweetDto dto) {
        var user = loginService.getUserById(UUID.fromString(token.getName()));

        log.info("Iniciando CreateTweetUseCase para usuário: {}", user.getUsername());

        var tweet = tweetService.createTweet(user, dto.content());

        log.info("CreateTweetUseCase completado com sucesso: tweetId={}", tweet.getTweetId());
        return tweet;
    }
}

