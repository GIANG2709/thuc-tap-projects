package com.example.batchprocessing.service;

import com.example.batchprocessing.config.S3Properties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;

@Service
public class S3FileService {

    private final S3Client s3Client;
    private final S3Properties properties;
    private final ResourceLoader resourceLoader;
    private final SampleFileService sampleFileService;

    public S3FileService(
            S3Client s3Client,
            S3Properties properties,
            ResourceLoader resourceLoader,
            SampleFileService sampleFileService
    ) {
        this.s3Client = s3Client;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
        this.sampleFileService = sampleFileService;
    }

    public byte[] downloadFile(String key) {
        if ("sample:students.xlsx".equalsIgnoreCase(key)) {
            return sampleFileService.createStudentExcelFile();
        }

        if (key.startsWith("classpath:") || key.startsWith("file:")) {
            return downloadLocalFile(key);
        }

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build();

        ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(request);
        return response.asByteArray();
    }

    private byte[] downloadLocalFile(String location) {
        Resource resource = resourceLoader.getResource(location);

        if (!resource.exists()) {
            throw new IllegalArgumentException("Local file does not exist: " + location);
        }

        try {
            return resource.getContentAsByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read local file: " + location, exception);
        }
    }
}
