package com.dawidbera.docvault.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.MetricDatum;
import software.amazon.awssdk.services.cloudwatch.model.PutMetricDataRequest;
import software.amazon.awssdk.services.cloudwatch.model.StandardUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CloudWatchMetricsServiceTest {

    @Test
    void recordUploadEmitsUploadCountMetricInDocumentVaultNamespace() {
        CloudWatchClient cloudWatchClient = mock(CloudWatchClient.class);
        CloudWatchMetricsService service = new CloudWatchMetricsService(cloudWatchClient);

        service.recordUpload();

        ArgumentCaptor<PutMetricDataRequest> captor = ArgumentCaptor.forClass(PutMetricDataRequest.class);
        verify(cloudWatchClient).putMetricData(captor.capture());

        PutMetricDataRequest request = captor.getValue();
        assertThat(request.namespace()).isEqualTo("DocumentVault");
        assertThat(request.metricData()).hasSize(1);

        MetricDatum datum = request.metricData().getFirst();
        assertThat(datum.metricName()).isEqualTo("UploadCount");
        assertThat(datum.unit()).isEqualTo(StandardUnit.COUNT);
        assertThat(datum.value()).isEqualTo(1.0);
        assertThat(datum.dimensions()).anySatisfy(dim -> {
            assertThat(dim.name()).isEqualTo("Service");
            assertThat(dim.value()).isEqualTo("doc-vault-backend");
        });
    }

    @Test
    void recordUploadSwallowsCloudWatchClientFailures() {
        CloudWatchClient cloudWatchClient = mock(CloudWatchClient.class);
        when(cloudWatchClient.putMetricData(any(PutMetricDataRequest.class)))
                .thenThrow(new RuntimeException("CloudWatch unavailable"));

        CloudWatchMetricsService service = new CloudWatchMetricsService(cloudWatchClient);

        assertThatCode(service::recordUpload).doesNotThrowAnyException();
    }
}
