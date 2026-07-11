package br.com.frameflow.domain.port.incoming;

import br.com.frameflow.domain.model.VideoDownload;
import java.util.UUID;

public interface DownloadVideoUseCase {

    VideoDownload download(UUID userId, UUID videoJobId);
}