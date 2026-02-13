package tech.buildrun.springsecurity.adapters;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import tech.buildrun.springsecurity.ports.PasswordEncoderPort;

@Component
@Slf4j
public class PasswordEncoderAdapter implements PasswordEncoderPort {

    private final BCryptPasswordEncoder bcryptPasswordEncoder;

    public PasswordEncoderAdapter(BCryptPasswordEncoder bcryptPasswordEncoder) {
        this.bcryptPasswordEncoder = bcryptPasswordEncoder;
        log.debug("PasswordEncoderAdapter inicializado com BCryptPasswordEncoder");
    }

    @Override
    public String encode(String rawPassword) {
        log.trace("Iniciando codificação de senha");

        var encodedPassword = bcryptPasswordEncoder.encode(rawPassword);

        log.trace("Senha codificada com sucesso");
        return encodedPassword;
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        log.trace("Validando correspondência de senha");

        var result = bcryptPasswordEncoder.matches(rawPassword, encodedPassword);

        if (result) {
            log.trace("Correspondência de senha validada com sucesso");
        } else {
            log.warn("Falha na validação de correspondência de senha");
        }

        return result;
    }
}

