package br.com.frameflow.infrastructure.persistence.repository;

import br.com.frameflow.infrastructure.persistence.entity.VideoJobEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoJobJpaRepository extends JpaRepository<VideoJobEntity, UUID> {

    Optional<VideoJobEntity> findByIdAndUserId(UUID id, UUID userId);

    List<VideoJobEntity> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
}