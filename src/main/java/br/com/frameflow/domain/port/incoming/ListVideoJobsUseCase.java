package br.com.frameflow.domain.port.incoming;

import br.com.frameflow.domain.model.VideoJob;
import java.util.List;
import java.util.UUID;

public interface ListVideoJobsUseCase {

    List<VideoJob> listByUser(UUID userId);
}