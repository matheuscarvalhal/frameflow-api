package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.model.User;
import br.com.frameflow.domain.port.incoming.RegisterUserUseCase;
import br.com.frameflow.domain.port.outcoming.PasswordHasherPort;
import br.com.frameflow.domain.port.outcoming.UserPersistencePort;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserUseCaseImpl implements RegisterUserUseCase {

    private final UserPersistencePort userPersistencePort;
    private final PasswordHasherPort passwordHasherPort;

    public RegisterUserUseCaseImpl(UserPersistencePort userPersistencePort, PasswordHasherPort passwordHasherPort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordHasherPort = passwordHasherPort;
    }

    @Override
    @Transactional
    public User register(String name, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userPersistencePort.existsByEmail(normalizedEmail)) {
            throw new BusinessException("E-mail ja cadastrado");
        }

        User user = new User(
                UUID.randomUUID(),
                name.trim(),
                normalizedEmail,
                passwordHasherPort.hash(password),
                OffsetDateTime.now()
        );

        return userPersistencePort.save(user);
    }
}