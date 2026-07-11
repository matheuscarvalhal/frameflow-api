package br.com.frameflow.domain.model;

import br.com.frameflow.domain.enums.VideoJobStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public class VideoJob {

    private final UUID id;
    private final UUID userId;
    private final String originalFilename;
    private final String inputPath;
    private final String outputPath;
    private final VideoJobStatus status;
    private final Integer frameCount;
    private final String errorMessage;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public VideoJob(
            UUID id,
            UUID userId,
            String originalFilename,
            String inputPath,
            String outputPath,
            VideoJobStatus status,
            Integer frameCount,
            String errorMessage,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.originalFilename = originalFilename;
        this.inputPath = inputPath;
        this.outputPath = outputPath;
        this.status = status;
        this.frameCount = frameCount;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public VideoJob markProcessing() {
        return copy(null, VideoJobStatus.PROCESSING, null, null);
    }

    public VideoJob markCompleted(String outputPath, int frameCount) {
        return copy(outputPath, VideoJobStatus.COMPLETED, frameCount, null);
    }

    public VideoJob markFailed(String errorMessage) {
        return copy(outputPath, VideoJobStatus.FAILED, frameCount, errorMessage);
    }

    private VideoJob copy(String outputPath, VideoJobStatus status, Integer frameCount, String errorMessage) {
        return new VideoJob(
                id,
                userId,
                originalFilename,
                inputPath,
                outputPath,
                status,
                frameCount,
                errorMessage,
                createdAt,
                OffsetDateTime.now()
        );
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getInputPath() {
        return inputPath;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public VideoJobStatus getStatus() {
        return status;
    }

    public Integer getFrameCount() {
        return frameCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}