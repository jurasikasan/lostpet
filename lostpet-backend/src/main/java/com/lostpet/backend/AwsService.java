package com.lostpet.backend;

import java.io.InputStream;

public interface AwsService {

    void uploadFile(
            String bucketName,
            String keyName,
            Long contentLength,
            String contentType,
            InputStream value
    );

    void deleteFile(
            String bucketName,
            String keyName
    );
}
