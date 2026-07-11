package br.com.frameflow.application.controller;

import br.com.frameflow.application.response.VideoJobResponse;
import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.model.VideoDownload;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.incoming.DownloadVideoUseCase;
import br.com.frameflow.domain.port.incoming.GetVideoJobUseCase;
import br.com.frameflow.domain.port.incoming.ListVideoJobsUseCase;
import br.com.frameflow.domain.port.incoming.UploadVideoUseCase;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/videos")
public class VideoController {

    private final UploadVideoUseCase uploadVideoUseCase;
    private final ListVideoJobsUseCase listVideoJobsUseCase;
    private final GetVideoJobUseCase getVideoJobUseCase;
    private final DownloadVideoUseCase downloadVideoUseCase;

    public VideoController(
            UploadVideoUseCase uploadVideoUseCase,
            ListVideoJobsUseCase listVideoJobsUseCase,
            GetVideoJobUseCase getVideoJobUseCase,
            DownloadVideoUseCase downloadVideoUseCase
    ) {
        this.uploadVideoUseCase = uploadVideoUseCase;
        this.listVideoJobsUseCase = listVideoJobsUseCase;
        this.getVideoJobUseCase = getVideoJobUseCase;
        this.downloadVideoUseCase = downloadVideoUseCase;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoJobResponse> upload(@RequestParam("video") MultipartFile video, Authentication authentication)
            throws IOException {
        if (video.isEmpty()) {
            throw new BusinessException("Arquivo de video e obrigatorio");
        }

        UUID userId = authenticatedUserId(authentication);
        VideoJob videoJob = uploadVideoUseCase.upload(userId, video.getOriginalFilename(), video.getInputStream());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(VideoJobResponse.from(videoJob));
    }

    @GetMapping
    public List<VideoJobResponse> list(Authentication authentication) {
        UUID userId = authenticatedUserId(authentication);
        return listVideoJobsUseCase.listByUser(userId).stream()
                .map(VideoJobResponse::from)
                .toList();
    }

    @GetMapping("/{videoJobId}")
    public VideoJobResponse getById(@PathVariable UUID videoJobId, Authentication authentication) {
        UUID userId = authenticatedUserId(authentication);
        return VideoJobResponse.from(getVideoJobUseCase.getById(userId, videoJobId));
    }

    @GetMapping("/{videoJobId}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID videoJobId, Authentication authentication) {
        UUID userId = authenticatedUserId(authentication);
        VideoDownload download = downloadVideoUseCase.download(userId, videoJobId);
        Path path = Path.of(download.path());
        if (!Files.exists(path)) {
            throw new BusinessException("Arquivo processado nao encontrado no storage");
        }

        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    private UUID authenticatedUserId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }
}