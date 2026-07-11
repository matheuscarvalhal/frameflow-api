package br.com.frameflow.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.frameflow.domain.enums.VideoJobStatus;
import br.com.frameflow.domain.exception.BusinessException;
import br.com.frameflow.domain.model.VideoJob;
import br.com.frameflow.domain.port.outcoming.VideoJobPersistencePort;
import br.com.frameflow.domain.port.outcoming.VideoJobQueuePort;
import br.com.frameflow.domain.port.outcoming.VideoStoragePort;
import java.io.ByteArrayInputStream;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UploadVideoUseCaseImplTest {

    @Mock
    private VideoStoragePort videoStoragePort;

    @Mock
    private VideoJobPersistencePort videoJobPersistencePort;

    @Mock
    private VideoJobQueuePort videoJobQueuePort;

    @InjectMocks
    private UploadVideoUseCaseImpl useCase;

    @Test
    void shouldCreatePendingJobAndPublishMessage() {
        UUID userId = UUID.randomUUID();
        ByteArrayInputStream content = new ByteArrayInputStream("video".getBytes());
        when(videoStoragePort.saveInput(eq(userId), any(UUID.class), eq("sample.mp4"), eq(content)))
                .thenReturn("uploads/sample.mp4");
        when(videoJobPersistencePort.save(any(VideoJob.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VideoJob videoJob = useCase.upload(userId, "sample.mp4", content);

        assertThat(videoJob.getUserId()).isEqualTo(userId);
        assertThat(videoJob.getOriginalFilename()).isEqualTo("sample.mp4");
        assertThat(videoJob.getInputPath()).isEqualTo("uploads/sample.mp4");
        assertThat(videoJob.getStatus()).isEqualTo(VideoJobStatus.PENDING);
        assertThat(videoJob.getOutputPath()).isNull();
        assertThat(videoJob.getFrameCount()).isNull();

        ArgumentCaptor<VideoJob> captor = ArgumentCaptor.forClass(VideoJob.class);
        verify(videoJobPersistencePort).save(captor.capture());
        verify(videoJobQueuePort).publish(videoJob.getId());
        assertThat(captor.getValue().getStatus()).isEqualTo(VideoJobStatus.PENDING);
    }

    @Test
    void shouldRejectUnsupportedFileExtension() {
        UUID userId = UUID.randomUUID();
        ByteArrayInputStream content = new ByteArrayInputStream("file".getBytes());

        assertThatThrownBy(() -> useCase.upload(userId, "document.pdf", content))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Formato de video nao suportado");
    }
}