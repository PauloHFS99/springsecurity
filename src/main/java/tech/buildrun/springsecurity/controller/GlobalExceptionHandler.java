package tech.buildrun.springsecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tech.buildrun.springsecurity.exceptions.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        log.warn("UserAlreadyExistsException capturada: {}", ex.getMessage());
        return buildErrorResponse("USER_ALREADY_EXISTS", ex.getMessage(),
                                 HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRoleNotFound(RoleNotFoundException ex) {
        log.error("RoleNotFoundException capturada: {}", ex.getMessage());
        return buildErrorResponse("ROLE_NOT_FOUND", ex.getMessage(),
                                 HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(InvalidUserDataException.class)
    public ResponseEntity<Map<String, String>> handleInvalidUserData(InvalidUserDataException ex) {
        log.warn("InvalidUserDataException capturada: {}", ex.getMessage());
        return buildErrorResponse("INVALID_USER_DATA", ex.getMessage(),
                                 HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
        log.warn("InvalidCredentialsException capturada: {}", ex.getMessage());
        return buildErrorResponse("INVALID_CREDENTIALS", ex.getMessage(),
                                 HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFound(UserNotFoundException ex) {
        log.warn("UserNotFoundException capturada: {}", ex.getMessage());
        return buildErrorResponse("USER_NOT_FOUND", ex.getMessage(),
                                 HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TweetNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTweetNotFound(TweetNotFoundException ex) {
        log.warn("TweetNotFoundException capturada: {}", ex.getMessage());
        return buildErrorResponse("TWEET_NOT_FOUND", ex.getMessage(),
                                 HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UnauthorizedTweetDeletionException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorizedTweetDeletion(UnauthorizedTweetDeletionException ex) {
        log.warn("UnauthorizedTweetDeletionException capturada: {}", ex.getMessage());
        return buildErrorResponse("UNAUTHORIZED_TWEET_DELETION", ex.getMessage(),
                                 HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException ex) {
        log.warn("BadCredentialsException capturada: {}", ex.getMessage());
        return buildErrorResponse("BAD_CREDENTIALS", "Usuário ou senha inválido",
                                 HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception ex) {
        log.error("Exceção genérica não esperada", ex);
        return buildErrorResponse("INTERNAL_SERVER_ERROR",
                                 "Erro interno do servidor",
                                 HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<Map<String, String>> buildErrorResponse(String error,
                                                                   String message,
                                                                   HttpStatus status) {
        log.debug("Construindo resposta de erro: error={}, status={}", error, status.value());

        var errorResponse = new HashMap<String, String>();
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        errorResponse.put("status", String.valueOf(status.value()));
        errorResponse.put("timestamp", Instant.now().toString());

        return new ResponseEntity<>(errorResponse, status);
    }
}



