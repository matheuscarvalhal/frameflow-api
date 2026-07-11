package br.com.frameflow.domain.port.incoming;

import br.com.frameflow.domain.model.VideoJob;
import java.io.InputStream;
import java.util.UUID;

public interface UploadVideoUseCase {

    VideoJob upload(UUID userId, String originalFilename, InputStream content);
}