package com.dawidbera.docvault.service;

import com.dawidbera.docvault.config.AwsProperties;
import com.dawidbera.docvault.dto.DocumentResponse;
import com.dawidbera.docvault.dto.PresignedDownloadResponse;
import com.dawidbera.docvault.model.DocumentEntity;
import com.dawidbera.docvault.repository.DocumentRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Coordinates document uploads, metadata persistence in PostgreSQL, and presigned downloads.
 */
@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentStorageService storageService;
    private final UploadMetricsPublisher uploadMetricsPublisher;
    private final AwsProperties awsProperties;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentStorageService storageService,
            UploadMetricsPublisher uploadMetricsPublisher,
            AwsProperties awsProperties
    ) {
        this.documentRepository = documentRepository;
        this.storageService = storageService;
        this.uploadMetricsPublisher = uploadMetricsPublisher;
        this.awsProperties = awsProperties;
    }

    /**
     * Validates and uploads a multipart file to S3, then records its metadata in PostgreSQL.
     *
     * @param file uploaded multipart file
     * @return saved document metadata
     */
    @Transactional
    public DocumentResponse uploadDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidDocumentException("Uploaded file must not be empty.");
        }

        String cleanName = S3DocumentStorageService.sanitizeFilename(file.getOriginalFilename());
        String contentType = (file.getContentType() == null || file.getContentType().isBlank())
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                : file.getContentType();

        String s3Key;
        try (InputStream stream = file.getInputStream()) {
            s3Key = storageService.upload(cleanName, contentType, file.getSize(), stream);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded file stream.", ex);
        }

        DocumentEntity saved = documentRepository.save(
                new DocumentEntity(cleanName, s3Key, contentType, file.getSize(), Instant.now())
        );
        uploadMetricsPublisher.recordUpload();
        return DocumentResponse.from(saved);
    }

    /**
     * Lists all stored documents ordered newest-first.
     *
     * @return list of document metadata payloads
     */
    @Transactional(readOnly = true)
    public List<DocumentResponse> listDocuments() {
        return documentRepository.findAllByOrderByUploadDateDesc()
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    /**
     * Generates a presigned S3 GET URL for the specified document ID.
     *
     * @param id document UUID
     * @return presigned download response
     */
    @Transactional(readOnly = true)
    public PresignedDownloadResponse getDownloadUrl(UUID id) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException(id));

        String url = storageService.generatePresignedDownloadUrl(document.getS3Key(), document.getName());
        long expiresInSeconds = Math.max(1L, awsProperties.presignedUrlMinutes()) * 60L;
        return new PresignedDownloadResponse(document.getId(), document.getName(), url, expiresInSeconds);
    }
}
