package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.exception.UnauthorizedException;
import br.com.frameflow.domain.model.User;
import br.com.frameflow.domain.port.incoming.AuthenticateUserUseCase;
import br.com.frameflow.domain.port.outcoming.PasswordHasherPort;
import br.com.frameflow.domain.port.outcoming.TokenProviderPort;
import br.com.frameflow.domain.port.outcoming.UserPersistencePort;
import org.springframework.stereotype.Service;

@Service
public class AuthenticateUserUseCaseImpl implements AuthenticateUserUseCase {

    private final UserPersistencePort userPersistencePort;
    private final PasswordHasherPort passwordHasherPort;
    private final TokenProviderPort tokenProviderPort;

    public AuthenticateUserUseCaseImpl(
            UserPersistencePort userPersistencePort,
            PasswordHasherPort passwordHasherPort,
            TokenProviderPort tokenProviderPort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.passwordHasherPort = passwordHasherPort;
        this.tokenProviderPort = tokenProviderPort;
    }

    @Override
    public String authenticate(String email, String password) {
        User user = userPersistencePort.findByEmail(email.trim().toLowerCase())
                .filter(found -> passwordHasherPort.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Credenciais invalidas"));

        return tokenProviderPort.generate(user);
    }
}