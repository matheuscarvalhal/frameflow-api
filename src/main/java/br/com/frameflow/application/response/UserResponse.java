package br.com.frameflow.application.response;

import br.com.frameflow.domain.model.User;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, OffsetDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}