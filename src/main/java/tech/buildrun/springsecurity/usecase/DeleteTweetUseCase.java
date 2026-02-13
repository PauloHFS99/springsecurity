package tech.buildrun.springsecurity.usecase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.AuthorizationService;
import tech.buildrun.springsecurity.service.TweetService;

import java.util.UUID;

@Component
@Slf4j
public class DeleteTweetUseCase {

    private final TweetService tweetService;
    private final AuthorizationService authorizationService;
    private final LoginService loginService;

    public DeleteTweetUseCase(TweetService tweetService, AuthorizationService authorizationService ,  LoginService loginService) {
         this.loginService = loginService;
        this.tweetService = tweetService;
        this.authorizationService = authorizationService;
    }

    public void execute(JwtAuthenticationToken token, Long tweetId) {
        var user = loginService.getUserById(UUID.fromString(token.getName()));

        log.info("Iniciando DeleteTweetUseCase: tweetId={}, usuário={}", tweetId, user.getUsername());

        var tweet = tweetService.getTweetById(tweetId);
        authorizationService.validateDeleteTweetPermission(user, tweet);
        tweetService.deleteTweet(tweetId);

        log.info("DeleteTweetUseCase completado com sucesso: tweetId={}", tweetId);
    }
}

