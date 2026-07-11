package br.com.frameflow.infrastructure.persistence.mapper;

import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.infrastructure.persistence.entity.VideoJobEntity;
import org.springframework.stereotype.Component;

@Component
public class VideoJobPersistenceMapper {

    public VideoJobEntity toEntity(VideoJob videoJob) {
        return new VideoJobEntity(
                videoJob.getId(),
                videoJob.getUserId(),
                videoJob.getOriginalFilename(),
                videoJob.getInputPath(),
                videoJob.getOutputPath(),
                videoJob.getStatus(),
                videoJob.getFrameCount(),
                videoJob.getErrorMessage(),
                videoJob.getCreatedAt(),
                videoJob.getUpdatedAt()
        );
    }

    public VideoJob toDomain(VideoJobEntity entity) {
        return new VideoJob(
                entity.getId(),
                entity.getUserId(),
                entity.getOriginalFilename(),
                entity.getInputPath(),
                entity.getOutputPath(),
                entity.getStatus(),
                entity.getFrameCount(),
                entity.getErrorMessage(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}