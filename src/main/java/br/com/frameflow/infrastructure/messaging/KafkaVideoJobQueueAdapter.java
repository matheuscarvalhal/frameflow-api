package br.com.frameflow.infrastructure.messaging;

import br.com.frameflow.domain.port.outcoming.VideoJobQueuePort;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaVideoJobQueueAdapter implements VideoJobQueuePort {

    private final KafkaTemplate<String, VideoJobMessage> kafkaTemplate;
    private final String topic;

    public KafkaVideoJobQueueAdapter(
            @Qualifier("videoJobKafkaTemplate") KafkaTemplate<String, VideoJobMessage> kafkaTemplate,
            @Value("${frameflow.messaging.video.topic:frameflow.video.process}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(UUID videoJobId) {
        kafkaTemplate.send(topic, videoJobId.toString(), new VideoJobMessage(videoJobId));
    }
}