package br.com.frameflow.domain.port.incoming;

public interface AuthenticateUserUseCase {

    String authenticate(String email, String password);
}