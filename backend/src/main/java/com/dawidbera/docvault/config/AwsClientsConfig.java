package com.dawidbera.docvault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

import java.net.URI;

/**
 * Configures AWS SDK v2 clients for S3, S3 presigning, and Secrets Manager.
 * Uses path-style addressing and endpoint overrides when targeting LocalStack.
 */
@Configuration
public class AwsClientsConfig {

    @Bean
    public AwsCredentialsProvider awsCredentialsProvider(AwsProperties properties) {
        if (hasText(properties.accessKey()) && hasText(properties.secretKey())) {
            return StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(properties.accessKey(), properties.secretKey())
            );
        }
        return DefaultCredentialsProvider.create();
    }

    @Bean
    public S3Client s3Client(AwsProperties properties, AwsCredentialsProvider credentialsProvider) {
        var builder = S3Client.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(credentialsProvider);

        if (hasText(properties.endpoint())) {
            builder.endpointOverride(URI.create(properties.endpoint()))
                    .forcePathStyle(true);
        }
        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner(AwsProperties properties, AwsCredentialsProvider credentialsProvider) {
        var builder = S3Presigner.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(credentialsProvider);

        if (hasText(properties.endpoint())) {
            builder.endpointOverride(URI.create(properties.endpoint()))
                    .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
        }
        return builder.build();
    }

    @Bean
    public SecretsManagerClient secretsManagerClient(
            AwsProperties properties,
            AwsCredentialsProvider credentialsProvider
    ) {
        var builder = SecretsManagerClient.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(credentialsProvider);

        if (hasText(properties.endpoint())) {
            builder.endpointOverride(URI.create(properties.endpoint()));
        }
        return builder.build();
    }

    @Bean
    public CloudWatchClient cloudWatchClient(
            AwsProperties properties,
            AwsCredentialsProvider credentialsProvider
    ) {
        var builder = CloudWatchClient.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(credentialsProvider);

        if (hasText(properties.endpoint())) {
            builder.endpointOverride(URI.create(properties.endpoint()));
        }
        return builder.build();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
