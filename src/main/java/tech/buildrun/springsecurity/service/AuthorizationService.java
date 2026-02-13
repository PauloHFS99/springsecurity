package tech.buildrun.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.UnauthorizedTweetDeletionException;

@Service
@Slf4j
public class AuthorizationService {

    public boolean canDeleteTweet(User user, Tweet tweet) {
        log.debug("Verificando autorização para deletar tweet: tweetId={}, userId={}",
                  tweet.getTweetId(), user.getUserId());

        var isAdmin = user.getRoles()
                .stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(Role.Values.ADMIN.name()));

        var isOwner = tweet.getUser().getUserId().equals(user.getUserId());

        boolean canDelete = isAdmin || isOwner;

        if (canDelete) {
            log.info("Autorização concedida para deletar tweet: tweetId={}, usuário={}, isAdmin={}, isOwner={}",
                     tweet.getTweetId(), user.getUsername(), isAdmin, isOwner);
        } else {
            log.warn("Autorização negada para deletar tweet: tweetId={}, usuário={}",
                     tweet.getTweetId(), user.getUsername());
        }

        return canDelete;
    }

    public void validateDeleteTweetPermission(User user, Tweet tweet) {
        if (!canDeleteTweet(user, tweet)) {
            log.warn("Tentativa de deleção não autorizada: usuário={}, tweetId={}",
                     user.getUsername(), tweet.getTweetId());
            throw new UnauthorizedTweetDeletionException(
                    "Você não tem permissão para deletar este tweet");
        }
    }
}

