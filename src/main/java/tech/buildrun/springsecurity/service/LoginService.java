package tech.buildrun.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tech.buildrun.springsecurity.controller.dto.LoginRequest;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.InvalidCredentialsException;
import tech.buildrun.springsecurity.exceptions.UserNotFoundException;
import tech.buildrun.springsecurity.repository.UserRepository;

import java.util.UUID;

@Service
@Slf4j
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User authenticate(LoginRequest loginRequest) {
        log.info("Iniciando autenticação para usuário: {}", loginRequest.username());

        var user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> {
                    log.warn("Tentativa de login com usuário inexistente: {}", loginRequest.username());
                    return new UserNotFoundException("Usuário não encontrado: " + loginRequest.username());
                });

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            log.warn("Senha inválida para usuário: {}", loginRequest.username());
            throw new InvalidCredentialsException("Usuário ou senha inválido");
        }

        log.info("Autenticação bem-sucedida para usuário: {}", loginRequest.username());
        return user;
    }

    public User getUserById(UUID userId) {
        log.debug("Buscando usuário por ID: {}", userId);

        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Usuário não encontrado com ID: {}", userId);
                    return new UserNotFoundException("Usuário não encontrado com ID: " + userId);
                });
    }
}

