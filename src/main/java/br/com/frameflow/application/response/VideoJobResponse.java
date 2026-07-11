package br.com.frameflow.application.response;

import br.com.frameflow.domain.enums.VideoJobStatus;
import br.com.frameflow.domain.model.VideoJob;
import java.time.OffsetDateTime;
import java.util.UUID;

public record VideoJobResponse(
        UUID id,
        String originalFilename,
        VideoJobStatus status,
        Integer frameCount,
        String errorMessage,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static VideoJobResponse from(VideoJob videoJob) {
        return new VideoJobResponse(
                videoJob.getId(),
                videoJob.getOriginalFilename(),
                videoJob.getStatus(),
                videoJob.getFrameCount(),
                videoJob.getErrorMessage(),
                videoJob.getCreatedAt(),
                videoJob.getUpdatedAt()
        );
    }
}