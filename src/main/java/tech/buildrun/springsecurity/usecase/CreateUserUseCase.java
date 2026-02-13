package tech.buildrun.springsecurity.usecase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.controller.dto.CreateUserDto;
import tech.buildrun.springsecurity.controller.dto.UserResponseDto;
import tech.buildrun.springsecurity.service.UserService;

@Component
@Slf4j
public class CreateUserUseCase {

    private final UserService userService;

    public CreateUserUseCase(UserService userService) {
        this.userService = userService;
    }

    public UserResponseDto execute(CreateUserDto dto) {
        log.info("Executando CreateUserUseCase para username: {}", dto.username());

        try {
            var user = userService.createUser(dto.username(), dto.password());
            log.info("UseCase CreateUserUseCase completado com sucesso para: {}", dto.username());

            return new UserResponseDto(user.getUserId(), user.getUsername());
        } catch (Exception e) {
            log.error("Erro na execução de CreateUserUseCase para username: {}", dto.username(), e);
            throw e;
        }
    }
}

