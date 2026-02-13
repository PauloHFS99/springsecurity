package tech.buildrun.springsecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tech.buildrun.springsecurity.controller.dto.LoginRequest;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.usecase.LoginUseCase;

@RestController
@Slf4j
public class TokenController {

    private final LoginUseCase loginUseCase;

    public TokenController(LoginUseCase loginUseCase) {
        this.loginUseCase = loginUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        log.info("POST /login - Tentativa de login para usuário: {}", loginRequest.username());

        var loginResponse = loginUseCase.execute(loginRequest);

        return ResponseEntity.ok(loginResponse);
    }
}