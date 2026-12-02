package com.dawidbera.docvault.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.Dimension;
import software.amazon.awssdk.services.cloudwatch.model.MetricDatum;
import software.amazon.awssdk.services.cloudwatch.model.PutMetricDataRequest;
import software.amazon.awssdk.services.cloudwatch.model.StandardUnit;

import java.time.Instant;

/**
 * Emits custom CloudWatch metrics for the Cloud-Native Document Vault.
 */
@Service
public class CloudWatchMetricsService implements UploadMetricsPublisher {

    public static final String NAMESPACE = "DocumentVault";
    public static final String UPLOAD_COUNT_METRIC = "UploadCount";

    private static final Logger log = LoggerFactory.getLogger(CloudWatchMetricsService.class);

    private final CloudWatchClient cloudWatchClient;

    public CloudWatchMetricsService(CloudWatchClient cloudWatchClient) {
        this.cloudWatchClient = cloudWatchClient;
    }

    /**
     * Publishes an {@code UploadCount = 1} datum in the {@code DocumentVault} namespace.
     * Failures are logged so transient telemetry errors do not abort document uploads.
     */
    @Override
    public void recordUpload() {
        try {
            MetricDatum datum = MetricDatum.builder()
                    .metricName(UPLOAD_COUNT_METRIC)
                    .unit(StandardUnit.COUNT)
                    .value(1.0)
                    .timestamp(Instant.now())
                    .dimensions(Dimension.builder()
                            .name("Service")
                            .value("doc-vault-backend")
                            .build())
                    .build();

            PutMetricDataRequest request = PutMetricDataRequest.builder()
                    .namespace(NAMESPACE)
                    .metricData(datum)
                    .build();

            cloudWatchClient.putMetricData(request);
        } catch (RuntimeException ex) {
            log.warn("Failed to emit CloudWatch {} metric: {}", UPLOAD_COUNT_METRIC, ex.getMessage());
        }
    }
}
