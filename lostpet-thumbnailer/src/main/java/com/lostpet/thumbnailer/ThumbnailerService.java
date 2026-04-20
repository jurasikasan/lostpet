package com.lostpet.thumbnailer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.imgscalr.Scalr;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThumbnailerService {

    private final S3Client s3Client;

    @Value("${app.storage.bucket}")
    private String bucket;

    @Value("${app.storage.public-url}")
    private String storagePublicUrl;

    public void createThumbnail(String fileUrl) throws IOException {
        // Extract S3 key from URL: http://minio:9000/lostpet/media/abc.jpg → media/abc.jpg
        String key = fileUrl.replace(storagePublicUrl + "/", "");

        log.info("Downloading original: bucket={}, key={}", bucket, key);
        byte[] originalBytes;
        try (var response = s3Client.getObject(GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build())) {
            originalBytes = response.readAllBytes();
        }

        BufferedImage original = ImageIO.read(new ByteArrayInputStream(originalBytes));
        if (original == null) {
            throw new IOException("Could not decode image: " + key);
        }

        BufferedImage thumbnail = Scalr.resize(
                original, Scalr.Method.ULTRA_QUALITY, Scalr.Mode.AUTOMATIC, 300, Scalr.OP_ANTIALIAS);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(thumbnail, "jpeg", out);
        byte[] thumbnailBytes = out.toByteArray();

        // media/abc.jpg → thumb/abc.jpg
        String filename = key.substring(key.lastIndexOf('/') + 1);
        String thumbnailKey = "thumb/" + filename;

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(thumbnailKey)
                        .contentType("image/jpeg")
                        .contentLength((long) thumbnailBytes.length)
                        .build(),
                RequestBody.fromBytes(thumbnailBytes));

        log.info("Thumbnail created: {}", thumbnailKey);
    }
}
