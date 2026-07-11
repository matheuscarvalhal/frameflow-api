package br.com.frameflow.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.frameflow.domain.exception.UnauthorizedException;
import br.com.frameflow.domain.model.User;
import br.com.frameflow.domain.port.outcoming.PasswordHasherPort;
import br.com.frameflow.domain.port.outcoming.TokenProviderPort;
import br.com.frameflow.domain.port.outcoming.UserPersistencePort;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserUseCaseImplTest {

    @Mock
    private UserPersistencePort userPersistencePort;

    @Mock
    private PasswordHasherPort passwordHasherPort;

    @Mock
    private TokenProviderPort tokenProviderPort;

    @InjectMocks
    private AuthenticateUserUseCaseImpl useCase;

    @Test
    void shouldAuthenticateUserAndReturnToken() {
        User user = new User(UUID.randomUUID(), "User", "user@fiap.com", "hashed", OffsetDateTime.now());
        when(userPersistencePort.findByEmail("user@fiap.com")).thenReturn(Optional.of(user));
        when(passwordHasherPort.matches("senha-teste", "hashed")).thenReturn(true);
        when(tokenProviderPort.generate(user)).thenReturn("jwt-token");

        String token = useCase.authenticate(" USER@FIAP.COM ", "senha-teste");

        assertThat(token).isEqualTo("jwt-token");
    }

    @Test
    void shouldRejectInvalidPassword() {
        User user = new User(UUID.randomUUID(), "User", "user@fiap.com", "hashed", OffsetDateTime.now());
        when(userPersistencePort.findByEmail("user@fiap.com")).thenReturn(Optional.of(user));
        when(passwordHasherPort.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> useCase.authenticate("user@fiap.com", "wrong"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Credenciais invalidas");
    }
}