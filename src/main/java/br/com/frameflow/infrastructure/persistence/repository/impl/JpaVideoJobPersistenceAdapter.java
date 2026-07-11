package br.com.frameflow.infrastructure.persistence.repository.impl;

import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import br.com.frameflow.infrastructure.persistence.mapper.VideoJobPersistenceMapper;
import br.com.frameflow.infrastructure.persistence.repository.VideoJobJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class JpaVideoJobPersistenceAdapter implements VideoJobPersistencePort {

    private final VideoJobJpaRepository repository;
    private final VideoJobPersistenceMapper mapper;

    public JpaVideoJobPersistenceAdapter(VideoJobJpaRepository repository, VideoJobPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public VideoJob save(VideoJob videoJob) {
        return mapper.toDomain(repository.save(mapper.toEntity(videoJob)));
    }

    @Override
    public Optional<VideoJob> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<VideoJob> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserId(id, userId).map(mapper::toDomain);
    }

    @Override
    public List<VideoJob> findAllByUserId(UUID userId) {
        return repository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}