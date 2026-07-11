package br.com.frameflow.domain.port.outcoming;

import br.com.frameflow.domain.model.User;
import java.util.Optional;
import java.util.UUID;

public interface UserPersistencePort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}