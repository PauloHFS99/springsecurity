package tech.buildrun.springsecurity.usecase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.controller.dto.LoginRequest;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.service.LoginService;
import tech.buildrun.springsecurity.service.TokenService;

@Component
@Slf4j
public class LoginUseCase {

    private final LoginService loginService;
    private final TokenService tokenService;

    public LoginUseCase(LoginService loginService, TokenService tokenService) {
        this.loginService = loginService;
        this.tokenService = tokenService;
    }

    public LoginResponse execute(LoginRequest loginRequest) {
        log.info("Iniciando LoginUseCase para: {}", loginRequest.username());

        var user = loginService.authenticate(loginRequest);
        var loginResponse = tokenService.generateToken(user);

        log.info("LoginUseCase completado com sucesso para: {}", loginRequest.username());
        return loginResponse;
    }
}

