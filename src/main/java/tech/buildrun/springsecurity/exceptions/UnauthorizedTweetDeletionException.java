package tech.buildrun.springsecurity.exceptions;

public class UnauthorizedTweetDeletionException extends RuntimeException {
    public UnauthorizedTweetDeletionException(String message) {
        super(message);
    }
}

