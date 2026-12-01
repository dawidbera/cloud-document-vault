package com.dawidbera.docvault.dto;

import java.time.Instant;

/**
 * Standard error response envelope returned by the REST API.
 */
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        Instant timestamp
) {
}
