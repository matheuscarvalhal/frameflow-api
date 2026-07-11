package br.com.frameflow.domain.port.incoming;

import br.com.frameflow.domain.model.User;

public interface RegisterUserUseCase {

    User register(String name, String email, String password);
}