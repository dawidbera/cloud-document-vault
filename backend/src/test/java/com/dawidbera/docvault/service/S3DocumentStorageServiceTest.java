package com.dawidbera.docvault.service;

import com.dawidbera.docvault.config.AwsProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class S3DocumentStorageServiceTest {

    private final S3Client s3Client = mock(S3Client.class);
    private final S3Presigner s3Presigner = mock(S3Presigner.class);
    private final AwsProperties awsProperties = new AwsProperties(
            "http://localhost:4566",
            "us-east-1",
            "test",
            "test",
            "doc-vault-documents",
            "doc-vault/db-credentials",
            15,
            false
    );
    private final S3DocumentStorageService storageService = new S3DocumentStorageService(
            s3Client,
            s3Presigner,
            awsProperties
    );

    @Test
    void uploadSanitizesFilenameAndStoresObjectInConfiguredBucket() {
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().eTag("etag-1").build());

        byte[] content = "hello vault".getBytes(StandardCharsets.UTF_8);
        String key = storageService.upload(
                "../../secret report (1).pdf",
                "application/pdf",
                content.length,
                new ByteArrayInputStream(content)
        );

        ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        assertThat(captor.getValue().bucket()).isEqualTo("doc-vault-documents");
        assertThat(captor.getValue().contentType()).isEqualTo("application/pdf");
        assertThat(key).startsWith("documents/").endsWith("-secret_report__1_.pdf");
    }

    @Test
    void generatePresignedDownloadUrlReturnsSignedUrl() throws Exception {
        PresignedGetObjectRequest presigned = mock(PresignedGetObjectRequest.class);
        when(presigned.url()).thenReturn(URI.create("http://localhost:4566/doc-vault-documents/documents/test.pdf?X-Amz-Signature=abc").toURL());
        when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class))).thenReturn(presigned);

        String url = storageService.generatePresignedDownloadUrl("documents/test.pdf", "test.pdf");

        assertThat(url).contains("http://localhost:4566/doc-vault-documents/documents/test.pdf");
    }
}
