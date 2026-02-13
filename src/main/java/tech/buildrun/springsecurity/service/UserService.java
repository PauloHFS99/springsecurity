package tech.buildrun.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.buildrun.springsecurity.controller.dto.UserResponseDto;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.User;
import tech.buildrun.springsecurity.exceptions.RoleNotFoundException;
import tech.buildrun.springsecurity.exceptions.UserAlreadyExistsException;
import tech.buildrun.springsecurity.ports.PasswordEncoderPort;
import tech.buildrun.springsecurity.repository.RoleRepository;
import tech.buildrun.springsecurity.repository.UserRepository;

import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoderPort passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(String username, String rawPassword) {
        log.info("Iniciando criação de usuário: username={}", username);

        try {
            validateUserDoesNotExist(username);
            log.debug("Validação de usuário única passou para: {}", username);

            var basicRole = findRoleByName(Role.Values.BASIC.name());
            log.debug("Role BASIC encontrada com ID: {}", basicRole.getRoleId());

            var user = buildUser(username, rawPassword, basicRole);
            log.debug("Objeto User construído para: {}", username);

            var savedUser = userRepository.save(user);
            log.info("Usuário criado com sucesso: userId={}, username={}",
                     savedUser.getUserId(), savedUser.getUsername());

            return savedUser;
        } catch (UserAlreadyExistsException | RoleNotFoundException e) {
            log.warn("Erro ao criar usuário {}: {}", username, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro inesperado ao criar usuário: {}", username, e);
            throw e;
        }
    }

    public List<UserResponseDto> listAllUsers() {
        log.debug("Recuperando lista de todos os usuários");
        var users = userRepository.findAll();
        log.info("Total de usuários recuperados: {}", users.size());

        return users.stream()
                .map(user -> new UserResponseDto(user.getUserId(), user.getUsername()))
                .toList();
    }

    private void validateUserDoesNotExist(String username) {
        log.debug("Validando se usuário já existe: {}", username);

        userRepository.findByUsername(username)
                .ifPresent(user -> {
                    log.warn("Tentativa de criar usuário duplicado: {}", username);
                    throw new UserAlreadyExistsException(username);
                });

        log.debug("Username {} está disponível", username);
    }

    private Role findRoleByName(String roleName) {
        log.debug("Buscando role: {}", roleName);

        return roleRepository.findByName(roleName)
                .orElseThrow(() -> {
                    log.error("Role não encontrada: {}", roleName);
                    return new RoleNotFoundException(roleName);
                });
    }

    private User buildUser(String username, String rawPassword, Role role) {
        log.trace("Construindo objeto User para username: {}", username);

        var user = new User();
        user.setUsername(username);

        var encodedPassword = passwordEncoder.encode(rawPassword);
        user.setPassword(encodedPassword);
        log.trace("Senha criptografada com sucesso para: {}", username);

        user.setRoles(Set.of(role));
        log.debug("Role {} atribuída ao usuário: {}", role.getName(), username);

        return user;
    }
}
