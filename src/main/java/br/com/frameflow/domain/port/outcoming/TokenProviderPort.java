package br.com.frameflow.domain.port.outcoming;

import br.com.frameflow.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public interface TokenProviderPort {

    String generate(User user);

    Optional<UUID> validateAndGetUserId(String token);
}