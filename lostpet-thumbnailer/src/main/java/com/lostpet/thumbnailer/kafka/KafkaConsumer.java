package com.lostpet.thumbnailer.kafka;

import com.lostpet.thumbnailer.ThumbnailerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaConsumer {

    private final ThumbnailerService thumbnailerService;

    @KafkaListener(topics = "image-created")
    public void onImageCreated(@Payload ImageDTO message) {
        log.info("image-created: id={}, file={}", message.getId(), message.getFile());
        try {
            thumbnailerService.createThumbnail(message.getFile());
        } catch (Exception e) {
            log.error("Failed to create thumbnail for image {}: {}", message.getId(), e.getMessage(), e);
        }
    }
}
