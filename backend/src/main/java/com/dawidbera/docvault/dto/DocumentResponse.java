package com.dawidbera.docvault.dto;

import com.dawidbera.docvault.model.DocumentEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * Public API representation of a stored document's metadata.
 */
public record DocumentResponse(
        UUID id,
        String name,
        String s3Key,
        String contentType,
        long sizeBytes,
        Instant uploadDate
) {
    public static DocumentResponse from(DocumentEntity entity) {
        return new DocumentResponse(
                entity.getId(),
                entity.getName(),
                entity.getS3Key(),
                entity.getContentType(),
                entity.getSizeBytes(),
                entity.getUploadDate()
        );
    }
}
