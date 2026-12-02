package com.dawidbera.docvault.service;

/**
 * Publishes operational telemetry metrics for document vault actions.
 */
public interface UploadMetricsPublisher {

    /**
     * Records a successful document upload event.
     */
    void recordUpload();
}
