package br.com.frameflow.domain.port.outcoming;

import br.com.frameflow.domain.model.VideoJob;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoJobPersistencePort {

    VideoJob save(VideoJob videoJob);

    Optional<VideoJob> findById(UUID id);

    Optional<VideoJob> findByIdAndUserId(UUID id, UUID userId);

    List<VideoJob> findAllByUserId(UUID userId);
}