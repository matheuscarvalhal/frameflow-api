package br.com.frameflow.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.frameflow.domain.enums.VideoJobStatus;
import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.exception.NotFoundException;
import br.com.frameflow.domain.model.VideoDownload;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VideoQueryUseCaseTest {

    @Mock
    private VideoJobPersistencePort videoJobPersistencePort;

    @Test
    void shouldListVideosByUser() {
        UUID userId = UUID.randomUUID();
        VideoJob videoJob = videoJob(userId, VideoJobStatus.PENDING, null);
        when(videoJobPersistencePort.findAllByUserId(userId)).thenReturn(List.of(videoJob));

        ListVideoJobsUseCaseImpl useCase = new ListVideoJobsUseCaseImpl(videoJobPersistencePort);

        assertThat(useCase.listByUser(userId)).containsExactly(videoJob);
    }

    @Test
    void shouldGetVideoByUserAndId() {
        UUID userId = UUID.randomUUID();
        VideoJob videoJob = videoJob(userId, VideoJobStatus.PROCESSING, null);
        when(videoJobPersistencePort.findByIdAndUserId(videoJob.getId(), userId)).thenReturn(Optional.of(videoJob));

        GetVideoJobUseCaseImpl useCase = new GetVideoJobUseCaseImpl(videoJobPersistencePort);

        assertThat(useCase.getById(userId, videoJob.getId())).isEqualTo(videoJob);
    }

    @Test
    void shouldThrowNotFoundWhenVideoDoesNotBelongToUser() {
        UUID userId = UUID.randomUUID();
        UUID videoJobId = UUID.randomUUID();
        when(videoJobPersistencePort.findByIdAndUserId(videoJobId, userId)).thenReturn(Optional.empty());

        GetVideoJobUseCaseImpl useCase = new GetVideoJobUseCaseImpl(videoJobPersistencePort);

        assertThatThrownBy(() -> useCase.getById(userId, videoJobId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Video nao encontrado");
    }

    @Test
    void shouldAllowDownloadWhenVideoIsCompleted() {
        UUID userId = UUID.randomUUID();
        VideoJob videoJob = videoJob(userId, VideoJobStatus.COMPLETED, "outputs/result.zip");
        when(videoJobPersistencePort.findByIdAndUserId(videoJob.getId(), userId)).thenReturn(Optional.of(videoJob));

        DownloadVideoUseCaseImpl useCase = new DownloadVideoUseCaseImpl(videoJobPersistencePort);
        VideoDownload download = useCase.download(userId, videoJob.getId());

        assertThat(download.filename()).isEqualTo("result.zip");
        assertThat(download.path()).isEqualTo("outputs/result.zip");
    }

    @Test
    void shouldRejectDownloadWhenVideoIsNotCompleted() {
        UUID userId = UUID.randomUUID();
        VideoJob videoJob = videoJob(userId, VideoJobStatus.PROCESSING, null);
        when(videoJobPersistencePort.findByIdAndUserId(videoJob.getId(), userId)).thenReturn(Optional.of(videoJob));

        DownloadVideoUseCaseImpl useCase = new DownloadVideoUseCaseImpl(videoJobPersistencePort);

        assertThatThrownBy(() -> useCase.download(userId, videoJob.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Download disponivel apenas para videos processados com sucesso");
    }

    private VideoJob videoJob(UUID userId, VideoJobStatus status, String outputPath) {
        OffsetDateTime now = OffsetDateTime.now();
        return new VideoJob(
                UUID.randomUUID(),
                userId,
                "video.mp4",
                "uploads/video.mp4",
                outputPath,
                status,
                null,
                null,
                now,
                now
        );
    }
}