package br.com.frameflow.application.usecase;

import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.incoming.ListVideoJobsUseCase;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ListVideoJobsUseCaseImpl implements ListVideoJobsUseCase {

    private final VideoJobPersistencePort videoJobPersistencePort;

    public ListVideoJobsUseCaseImpl(VideoJobPersistencePort videoJobPersistencePort) {
        this.videoJobPersistencePort = videoJobPersistencePort;
    }

    @Override
    public List<VideoJob> listByUser(UUID userId) {
        return videoJobPersistencePort.findAllByUserId(userId);
    }
}