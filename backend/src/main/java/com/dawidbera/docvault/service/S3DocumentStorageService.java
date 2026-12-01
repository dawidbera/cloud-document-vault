package com.dawidbera.docvault.service;

import com.dawidbera.docvault.config.AwsProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

/**
 * AWS S3 implementation of {@link DocumentStorageService} using AWS SDK v2.
 */
@Service
public class S3DocumentStorageService implements DocumentStorageService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final AwsProperties awsProperties;

    public S3DocumentStorageService(S3Client s3Client, S3Presigner s3Presigner, AwsProperties awsProperties) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.awsProperties = awsProperties;
    }

    @Override
    public String upload(String originalFilename, String contentType, long sizeBytes, InputStream content) {
        String s3Key = "documents/" + UUID.randomUUID() + "-" + sanitizeFilename(originalFilename);
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(awsProperties.documentsBucket())
                .key(s3Key)
                .contentType(contentType)
                .contentLength(sizeBytes)
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(content, sizeBytes));
        return s3Key;
    }

    @Override
    public String generatePresignedDownloadUrl(String s3Key, String downloadFilename) {
        String safeName = sanitizeFilename(downloadFilename);
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(awsProperties.documentsBucket())
                .key(s3Key)
                .responseContentDisposition("attachment; filename=\"" + safeName + "\"")
                .build();

        long minutes = Math.max(1L, awsProperties.presignedUrlMinutes());
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(minutes))
                .getObjectRequest(getObjectRequest)
                .build();

        PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(presignRequest);
        return presigned.url().toString();
    }

    /**
     * Strips path segments and unsafe characters so uploaded names cannot traverse S3 prefixes or break headers.
     */
    static String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "document";
        }
        String baseName = filename.replace('\\', '/');
        int lastSlash = baseName.lastIndexOf('/');
        if (lastSlash >= 0) {
            baseName = baseName.substring(lastSlash + 1);
        }
        String sanitized = baseName.replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitized.isBlank() ? "document" : sanitized;
    }
}
