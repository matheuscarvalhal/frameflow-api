package br.com.frameflow.domain.port.outcoming;

import java.io.InputStream;
import java.util.UUID;

public interface VideoStoragePort {

    String saveInput(UUID userId, UUID videoJobId, String originalFilename, InputStream content);
}