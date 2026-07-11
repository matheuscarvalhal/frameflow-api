package br.com.frameflow.domain.port.incoming;

import br.com.frameflow.domain.model.VideoJob;
import java.util.UUID;

public interface GetVideoJobUseCase {

    VideoJob getById(UUID userId, UUID videoJobId);
}
