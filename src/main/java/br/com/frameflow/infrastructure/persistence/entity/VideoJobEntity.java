package br.com.frameflow.infrastructure.persistence.entity;

import br.com.frameflow.domain.enums.VideoJobStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "video_jobs")
public class VideoJobEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "input_path", nullable = false)
    private String inputPath;

    @Column(name = "output_path")
    private String outputPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private VideoJobStatus status;

    @Column(name = "frame_count")
    private Integer frameCount;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected VideoJobEntity() {
    }

    public VideoJobEntity(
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