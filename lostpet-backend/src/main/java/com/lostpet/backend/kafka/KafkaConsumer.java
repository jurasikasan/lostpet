package com.lostpet.backend.kafka;

import com.lostpet.backend.image.Image;
import com.lostpet.backend.image.ImageRepository;
import com.lostpet.backend.pet.Pet;
import com.lostpet.backend.pet.PetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
public class KafkaConsumer {

    @Autowired
    private ImageRepository imageRepository;
    @Autowired
    private PetRepository petRepository;

    @KafkaListener(topics = "no-pet-detected", containerFactory = "imageKafkaListenerFactory")
    public void listenSpam(@Payload ImageDTO payload) {
        log.info("no-pet-detected: id={}", payload.getId());
        Optional<Image> optImage = imageRepository.findById(payload.getId());
        if (optImage.isEmpty()) {
            log.warn("Image not found: id={}", payload.getId());
            return;
        }
        Image image = optImage.get();
        image.setStatus((short) 1);
        imageRepository.save(image);
    }

    @KafkaListener(topics = "pet-extracted", containerFactory = "petKafkaListenerFactory")
    public void listenExtracted(@Payload PetExtractedDTO payload) {
        log.info("pet-extracted: id={}", payload.getId());
        Optional<Image> optImage = imageRepository.findById(payload.getId());
        if (optImage.isEmpty()) {
            log.warn("Image not found: id={}", payload.getId());
            return;
        }
        Image image = optImage.get();
        image.setStatus((short) 1);
        imageRepository.save(image);

        Pet pet = Pet.builder()
                .imageId(payload.getId())
                .score(payload.getScore())
                .clazz(payload.getClazz())
                .embedding(payload.getEmbedding())
                .geoLocation(Pet.createPoint(image.getLat(), image.getLon()))
                .box(payload.getBox())
                .reportedAt(image.getCreatedAt())
                .createdAt(new Date())
                .build();
        petRepository.save(pet);
    }
}
