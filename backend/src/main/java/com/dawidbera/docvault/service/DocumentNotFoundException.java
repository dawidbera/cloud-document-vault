package com.dawidbera.docvault.service;

import java.util.UUID;

/**
 * Thrown when a requested document ID does not exist in the metadata repository.
 */
public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(UUID id) {
        super("Document not found: " + id);
    }
}
