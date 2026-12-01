package com.dawidbera.docvault.service;

/**
 * Thrown when an uploaded document fails validation (e.g. empty file or invalid filename).
 */
public class InvalidDocumentException extends RuntimeException {

    public InvalidDocumentException(String message) {
        super(message);
    }
}
