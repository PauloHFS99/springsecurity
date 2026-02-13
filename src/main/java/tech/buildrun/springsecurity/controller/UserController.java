package tech.buildrun.springsecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tech.buildrun.springsecurity.controller.dto.CreateUserDto;
import tech.buildrun.springsecurity.controller.dto.UserResponseDto;
import tech.buildrun.springsecurity.service.UserService;
import tech.buildrun.springsecurity.usecase.CreateUserUseCase;

import java.util.List;

@RestController
@Slf4j
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final UserService userService;

    public UserController(CreateUserUseCase createUserUseCase,
                          UserService userService) {
        this.createUserUseCase = createUserUseCase;
        this.userService = userService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponseDto> newUser(@RequestBody CreateUserDto dto) {
        log.info("POST /users - Criando novo usuário: {}", dto.username());

        var response = createUserUseCase.execute(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<List<UserResponseDto>> listUsers() {
        log.info("GET /users - Listando todos os usuários");

        var userDtos = userService.listAllUsers();

        return ResponseEntity.ok(userDtos);
    }
}
