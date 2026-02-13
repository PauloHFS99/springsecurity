package tech.buildrun.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.entities.Role;
import tech.buildrun.springsecurity.entities.User;

import java.time.Instant;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TokenService {

    private static final String ISSUER = "mybackend";
    private static final Long EXPIRES_IN_SECONDS = 300L;

    private final JwtEncoder jwtEncoder;

    public TokenService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse generateToken(User user) {
        log.debug("Gerando token JWT para usuário: {}", user.getUsername());

        var now = Instant.now();
        var expiresAt = now.plusSeconds(EXPIRES_IN_SECONDS);

        var scopes = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.joining(" "));

        log.debug("Roles do usuário: {}", scopes);

        var claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(user.getUserId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("scope", scopes)
                .build();

        var jwtValue = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

        log.info("Token JWT gerado com sucesso para usuário: {}", user.getUsername());
        return new LoginResponse(jwtValue, EXPIRES_IN_SECONDS);
    }
}

