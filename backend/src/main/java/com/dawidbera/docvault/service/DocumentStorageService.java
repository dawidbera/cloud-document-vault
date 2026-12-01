package com.dawidbera.docvault.service;

import java.io.InputStream;

/**
 * Abstraction for object storage operations backing the Document Vault.
 */
public interface DocumentStorageService {

    /**
     * Stores document bytes in object storage and returns the generated object key.
     *
     * @param originalFilename sanitized filename supplied by the caller
     * @param contentType MIME content type
     * @param sizeBytes exact byte length of the stream
     * @param content stream containing the file payload
     * @return unique object key inside the documents bucket
     */
    String upload(String originalFilename, String contentType, long sizeBytes, InputStream content);

    /**
     * Generates a time-limited presigned GET URL for downloading an existing object.
     *
     * @param s3Key stored object key
     * @param downloadFilename suggested filename for Content-Disposition header
     * @return presigned download URL
     */
    String generatePresignedDownloadUrl(String s3Key, String downloadFilename);
}
