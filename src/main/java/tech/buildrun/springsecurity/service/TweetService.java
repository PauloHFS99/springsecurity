package tech.buildrun.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.buildrun.springsecurity.entities.Tweet;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.TweetNotFoundException;
import tech.buildrun.springsecurity.repository.TweetRepository;

@Service
@Slf4j
public class TweetService {

    private final TweetRepository tweetRepository;

    public TweetService(TweetRepository tweetRepository) {
        this.tweetRepository = tweetRepository;
    }

    @Transactional
    public Tweet createTweet(User user, String content) {
        log.info("Criando novo tweet para usuário: {}", user.getUsername());

        var tweet = new Tweet();
        tweet.setUser(user);
        tweet.setContent(content);

        var savedTweet = tweetRepository.save(tweet);

        log.info("Tweet criado com sucesso: tweetId={}, usuário={}", savedTweet.getTweetId(), user.getUsername());
        return savedTweet;
    }

    public Tweet getTweetById(Long tweetId) {
        log.debug("Buscando tweet por ID: {}", tweetId);

        return tweetRepository.findById(tweetId)
                .orElseThrow(() -> {
                    log.warn("Tweet não encontrado com ID: {}", tweetId);
                    return new TweetNotFoundException("Tweet não encontrado com ID: " + tweetId);
                });
    }

    @Transactional
    public void deleteTweet(Long tweetId) {
        log.info("Deletando tweet com ID: {}", tweetId);

        if (!tweetRepository.existsById(tweetId)) {
            log.warn("Tentativa de deletar tweet inexistente: {}", tweetId);
            throw new TweetNotFoundException("Tweet não encontrado com ID: " + tweetId);
        }

        tweetRepository.deleteById(tweetId);
        log.info("Tweet deletado com sucesso: {}", tweetId);
    }
}

