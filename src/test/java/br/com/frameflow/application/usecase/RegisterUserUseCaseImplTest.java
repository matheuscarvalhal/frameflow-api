package br.com.frameflow.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.model.User;
import br.com.frameflow.domain.port.outcoming.PasswordHasherPort;
import br.com.frameflow.domain.port.outcoming.UserPersistencePort;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseImplTest {

    @Mock
    private UserPersistencePort userPersistencePort;

    @Mock
    private PasswordHasherPort passwordHasherPort;

    @InjectMocks
    private RegisterUserUseCaseImpl useCase;

    @Test
    void shouldRegisterUserWithNormalizedEmailAndHashedPassword() {
        when(userPersistencePort.existsByEmail("user@fiap.com")).thenReturn(false);
        when(passwordHasherPort.hash("senha-teste")).thenReturn("hashed-password");
        when(userPersistencePort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = useCase.register(" User ", "USER@FIAP.COM", "senha-teste");

        assertThat(user.getName()).isEqualTo("User");
        assertThat(user.getEmail()).isEqualTo("user@fiap.com");
        assertThat(user.getPasswordHash()).isEqualTo("hashed-password");
        assertThat(user.getId()).isNotNull();
        assertThat(user.getCreatedAt()).isBeforeOrEqualTo(OffsetDateTime.now());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userPersistencePort).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("user@fiap.com");
    }

    @Test
    void shouldRejectDuplicatedEmail() {
        when(userPersistencePort.existsByEmail("user@fiap.com")).thenReturn(true);

        assertThatThrownBy(() -> useCase.register("User", "user@fiap.com", "senha-teste"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("E-mail ja cadastrado");
    }
}