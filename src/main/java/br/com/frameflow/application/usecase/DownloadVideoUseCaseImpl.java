package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.enums.VideoJobStatus;
import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.exception.NotFoundException;
import br.com.frameflow.domain.model.VideoDownload;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.incoming.DownloadVideoUseCase;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DownloadVideoUseCaseImpl implements DownloadVideoUseCase {

    private final VideoJobPersistencePort videoJobPersistencePort;

    public DownloadVideoUseCaseImpl(VideoJobPersistencePort videoJobPersistencePort) {
        this.videoJobPersistencePort = videoJobPersistencePort;
    }

    @Override
    public VideoDownload download(UUID userId, UUID videoJobId) {
        VideoJob videoJob = videoJobPersistencePort.findByIdAndUserId(videoJobId, userId)
                .orElseThrow(() -> new NotFoundException("Video nao encontrado"));

        if (videoJob.getStatus() != VideoJobStatus.COMPLETED || videoJob.getOutputPath() == null) {
            throw new BusinessException("Download disponivel apenas para videos processados com sucesso");
        }

        String filename = Path.of(videoJob.getOutputPath()).getFileName().toString();
        return new VideoDownload(filename, videoJob.getOutputPath());
    }
}