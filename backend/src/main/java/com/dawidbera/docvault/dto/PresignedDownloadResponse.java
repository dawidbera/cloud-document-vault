package com.dawidbera.docvault.dto;

import java.util.UUID;

/**
 * Response payload containing a time-limited presigned S3 download URL.
 */
public record PresignedDownloadResponse(
        UUID documentId,
        String name,
        String downloadUrl,
        long expiresInSeconds
) {
}
