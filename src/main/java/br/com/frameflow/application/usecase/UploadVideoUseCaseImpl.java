package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.enums.VideoJobStatus;
import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.incoming.UploadVideoUseCase;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import br.com.frameflow.domain.port.outcoming.VideoJobQueuePort;
import br.com.frameflow.domain.port.outcoming.VideoStoragePort;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UploadVideoUseCaseImpl implements UploadVideoUseCase {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("mp4", "avi", "mov", "mkv", "wmv", "flv", "webm");

    private final VideoStoragePort videoStoragePort;
    private final VideoJobPersistencePort videoJobPersistencePort;
    private final VideoJobQueuePort videoJobQueuePort;

    public UploadVideoUseCaseImpl(
            VideoStoragePort videoStoragePort,
            VideoJobPersistencePort videoJobPersistencePort,
            VideoJobQueuePort videoJobQueuePort
    ) {
        this.videoStoragePort = videoStoragePort;
        this.videoJobPersistencePort = videoJobPersistencePort;
        this.videoJobQueuePort = videoJobQueuePort;
    }

    @Override
    @Transactional
    public VideoJob upload(UUID userId, String originalFilename, InputStream content) {
        validateFilename(originalFilename);

        UUID videoJobId = UUID.randomUUID();
        String inputPath = videoStoragePort.saveInput(userId, videoJobId, originalFilename, content);
        OffsetDateTime now = OffsetDateTime.now();

        VideoJob videoJob = new VideoJob(
                videoJobId,
                userId,
                originalFilename,
                inputPath,
                null,
                VideoJobStatus.PENDING,
                null,
                null,
                now,
                now
        );

        VideoJob saved = videoJobPersistencePort.save(videoJob);
        videoJobQueuePort.publish(saved.getId());
        return saved;
    }

    private void validateFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new BusinessException("Nome do arquivo e obrigatorio");
        }

        String extension = extractExtension(originalFilename);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("Formato de video nao suportado");
        }
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}