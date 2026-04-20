package com.lostpet.backend;

import java.util.UUID;

public class FileUtils {

    public static String getExtension(String fileName) {
        return "." + fileName.split("\\.(?=[^\\.]+$)")[1];
    }

    public static String getNameForS3(String filename) {
        return UUID.randomUUID() + getExtension(filename);
    }
}
