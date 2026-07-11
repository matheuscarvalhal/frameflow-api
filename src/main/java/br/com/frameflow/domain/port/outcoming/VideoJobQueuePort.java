package br.com.frameflow.domain.port.outcoming;

import java.util.UUID;

public interface VideoJobQueuePort {

    void publish(UUID videoJobId);
}