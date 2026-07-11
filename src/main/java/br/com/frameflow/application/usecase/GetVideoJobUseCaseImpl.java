package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.exception.NotFoundException;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.incoming.GetVideoJobUseCase;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class GetVideoJobUseCaseImpl implements GetVideoJobUseCase {

    private final VideoJobPersistencePort videoJobPersistencePort;

    public GetVideoJobUseCaseImpl(VideoJobPersistencePort videoJobPersistencePort) {
        this.videoJobPersistencePort = videoJobPersistencePort;
    }

    @Override
    public VideoJob getById(UUID userId, UUID videoJobId) {
        return videoJobPersistencePort.findByIdAndUserId(videoJobId, userId)
                .orElseThrow(() -> new NotFoundException("Video nao encontrado"));
    }
}