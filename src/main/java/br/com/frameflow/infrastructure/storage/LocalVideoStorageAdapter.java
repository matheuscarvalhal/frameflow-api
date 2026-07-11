package br.com.frameflow.infrastructure.storage;

import br.com.frameflow.domain.port.outcoming.VideoStoragePort;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocalVideoStorageAdapter implements VideoStoragePort {

    private final Path uploadRoot;

    public LocalVideoStorageAdapter(@Value("${frameflow.storage.upload-dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir);
    }

    @Override
    public String saveInput(UUID userId, UUID videoJobId, String originalFilename, InputStream content) {
        try {
            Path userDir = uploadRoot.resolve(userId.toString());
            Files.createDirectories(userDir);

            String extension = extensionOf(originalFilename);
            String storedFilename = videoJobId + (extension.isBlank() ? "" : "." + extension);
            Path destination = userDir.resolve(storedFilename);
            Files.copy(content, destination, StandardCopyOption.REPLACE_EXISTING);
            return destination.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Erro ao salvar video", exception);
        }
    }

    private String extensionOf(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}