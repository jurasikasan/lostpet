package com.lostpet.backend;

import com.lostpet.backend.image.Image;
import com.lostpet.backend.image.ImageRepository;
import com.lostpet.backend.kafka.KafkaProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class StartupApplicationListener implements ApplicationListener<ContextRefreshedEvent> {

    private final ImageRepository imageRepository;
    private final KafkaProducer kafkaProducer;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        List<Image> unprocessed = imageRepository.findAllByStatus(null);
        if (unprocessed.isEmpty()) {
            log.info("Startup: no unprocessed images.");
            return;
        }
        log.info("Startup: re-queuing {} unprocessed image(s).", unprocessed.size());
        for (Image image : unprocessed) {
            kafkaProducer.sendMessage(
                    "image-created",
                    image.getId().toString(),
                    com.lostpet.backend.kafka.ImageDTO.builder()
                            .id(image.getId())
                            .file(image.getOriginalFile())
                            .build()
            );
        }
    }
}
